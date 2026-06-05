package com.fridgeai.agent;

import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 工具注册中心 — 策略模式 + Spring IoC 自动发现
 * 参考 Claude Code s02：新增工具只需实现 ToolHandler 接口
 */
@Component
@Slf4j
public class ToolChain {

    private final Map<String, ToolHandler> handlers = new ConcurrentHashMap<>();
    private final List<ToolDefinition> definitions = new ArrayList<>();

    @Autowired
    private List<ToolHandler> toolHandlers;

    @PostConstruct
    public void init() {
        for (ToolHandler handler : toolHandlers) {
            handlers.put(handler.getName(), handler);
            definitions.add(handler.getDefinition());
            log.info("Registered tool: {}", handler.getName());
        }
        log.info("Total tools registered: {}", handlers.size());
    }

    public ToolResult execute(String toolName, AgentContext context, Map<String, Object> input) {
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
