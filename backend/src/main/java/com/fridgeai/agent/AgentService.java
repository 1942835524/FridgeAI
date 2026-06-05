package com.fridgeai.agent;

import com.fridgeai.agent.model.ClaudeResponse;
import com.fridgeai.agent.model.Message;
import com.fridgeai.agent.model.StopReason;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.agent.model.ToolUseBlock;
import com.fridgeai.common.AgentContext;
import com.fridgeai.common.AgentContextHolder;
import com.fridgeai.service.CompactService;
import com.fridgeai.service.MemoryService;
import com.fridgeai.service.MemoryService.UserMemory;
import com.fridgeai.service.SystemPromptBuilder;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class AgentService {

    @Autowired
    private ClaudeClient claudeClient;

    @Autowired
    private ToolChain toolChain;

    @Autowired
    private MemoryService memoryService;

    @Autowired
    private CompactService compactService;

    @Autowired
    private SystemPromptBuilder promptBuilder;

    @Autowired
    private Cache<String, List<Message>> sessionMessageCache;

    /** 有界线程池：最多 8 个并发 Agent 循环 */
    private final ExecutorService executor = new ThreadPoolExecutor(
        2, 8, 60L, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(16),
        new ThreadPoolExecutor.CallerRunsPolicy()
    );

    /**
     * Agent 核心循环（SSE 流式返回）
     */
    public SseEmitter agentLoop(String sessionId, Long userId, String userMessage) {
        SseEmitter emitter = new SseEmitter(300_000L);

        executor.submit(() -> {
            AgentContext context = AgentContext.builder()
                .userId(userId)
                .sessionId(sessionId)
                .build();
            AgentContextHolder.set(context);

            try {
                // 1. 加载用户记忆
                UserMemory memory = memoryService.loadMemory(userId);

                // 2. 从 Caffeine 获取或创建消息列表（自动淘汰 + 线程安全）
                List<Message> messages = sessionMessageCache.get(
                    sessionId, k -> Collections.synchronizedList(new ArrayList<>()));
                messages.add(Message.user(userMessage));

                // 3. 上下文压缩
                messages = compactService.compactIfNeeded(messages);

                // 4. 动态 System Prompt
                String systemPrompt = promptBuilder.build(userId, memory);

                // 5. Agent 核心循环
                int round = 0;
                while (round++ < 30) {
                    log.info("Agent loop round {}, session={}", round, sessionId);

                    ClaudeResponse response = claudeClient.chat(
                        systemPrompt, messages, toolChain.getToolDefinitions());

                    messages.add(Message.assistant(response.getContent()));

                    // 没有工具调用，输出最终回答
                    if (response.getStopReason() != StopReason.TOOL_USE) {
                        String text = response.getTextBlocks().stream()
                            .map(b -> b.getText())
                            .reduce("", (a, b) -> a + b);
                        sendSse(emitter, text);
                        break;
                    }

                    // 执行工具调用
                    for (ToolUseBlock toolUse : response.getToolUses()) {
                        log.info("Executing tool: {}, toolUseId={}", toolUse.getName(), toolUse.getId());
                        sendSse(emitter, "[调用工具: " + toolUse.getName() + "]\n");

                        ToolResult result = toolChain.execute(
                            toolUse.getName(), toolUse.getId(), context, toolUse.getInput());

                        List<com.fridgeai.agent.model.ContentBlock> toolResultBlocks = List.of(
                            com.fridgeai.agent.model.ContentBlock.toolResult(toolUse.getId(), result.getContent()));
                        messages.add(Message.user(toolResultBlocks));
                    }
                }

                // 6. 对话结束后提取记忆
                memoryService.extractAndSave(userId, messages);
                sessionMessageCache.put(sessionId, messages);
                emitter.complete();

            } catch (Exception e) {
                log.error("Agent loop error, session={}", sessionId, e);
                try {
                    sendSse(emitter, "抱歉，处理出错了：" + e.getMessage());
                } catch (IOException ex) {
                    // ignore
                }
                emitter.completeWithError(e);
            } finally {
                AgentContextHolder.clear();
            }
        });

        return emitter;
    }

    private void sendSse(SseEmitter emitter, String data) throws IOException {
        emitter.send(SseEmitter.event()
            .data(data)
            .name("message"));
    }
}
