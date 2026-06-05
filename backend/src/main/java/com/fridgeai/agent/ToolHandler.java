package com.fridgeai.agent;

import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;

import java.util.Map;

/**
 * 工具接口 — 所有工具实现此接口
 * 参考 Claude Code s02：每个工具 = 一个 handler + 一个 schema 定义
 */
public interface ToolHandler {

    String getName();

    String getDescription();

    ToolDefinition getDefinition();

    /**
     * 执行工具
     * @param context Agent 上下文（包含 userId, sessionId）
     * @param input   LLM 传入的参数
     * @return 工具执行结果
     */
    ToolResult execute(AgentContext context, Map<String, Object> input);
}
