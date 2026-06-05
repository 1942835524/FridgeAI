package com.fridgeai.agent;

import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 工具注册中心 — 策略模式 + Spring IoC 自动发现
 * 增加幂等性检查，防止 LLM 重试导致重复执行
 */
@Component
@Slf4j
public class ToolChain {

    private final Map<String, ToolHandler> handlers = new ConcurrentHashMap<>();
    private final List<ToolDefinition> definitions = new ArrayList<>();

    @Autowired
    private List<ToolHandler> toolHandlers;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String IDEMPOTENCY_KEY_PREFIX = "tool:idempotent:";
    private static final long IDEMPOTENCY_TTL_HOURS = 1;

    @PostConstruct
    public void init() {
        for (ToolHandler handler : toolHandlers) {
            handlers.put(handler.getName(), handler);
            definitions.add(handler.getDefinition());
            log.info("Registered tool: {}", handler.getName());
        }
        log.info("Total tools registered: {}", handlers.size());
    }

    /**
     * 执行工具（带幂等性检查）
     * @param toolUseId LLM 下发的 tool_use ID，作为幂等键
     */
    public ToolResult execute(String toolName, String toolUseId, AgentContext context, Map<String, Object> input) {
        // 幂等性检查：同一个 toolUseId 只执行一次
        if (toolUseId != null) {
            String idempotencyKey = IDEMPOTENCY_KEY_PREFIX + toolUseId;
            Boolean isNew = redisTemplate.opsForValue()
                .setIfAbsent(idempotencyKey, "1", IDEMPOTENCY_TTL_HOURS, TimeUnit.HOURS);
            if (Boolean.FALSE.equals(isNew)) {
                log.warn("Duplicate tool call detected: toolUseId={}", toolUseId);
                return ToolResult.success("[已执行，跳过重复调用]");
            }
        }

        ToolHandler handler = handlers.get(toolName);
        if (handler == null) {
            log.warn("Unknown tool: {}", toolName);
            return ToolResult.error("Unknown tool: " + toolName);
        }
        try {
            return handler.execute(context, input);
        } catch (Exception e) {
            log.error("Tool execution failed: tool={}", toolName, e);
            return ToolResult.error("工具执行失败: " + e.getMessage());
        }
    }

    public List<ToolDefinition> getToolDefinitions() {
        return definitions;
    }
}
