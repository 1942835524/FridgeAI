package com.fridgeai.agent.model;

import lombok.Data;

@Data
public class ToolResult {

    private boolean success;
    private String content;
    private String toolUseId;

    public static ToolResult success(String content) {
        ToolResult result = new ToolResult();
        result.setSuccess(true);
        result.setContent(content);
        return result;
    }

    public static ToolResult success(String toolUseId, String content) {
        ToolResult result = new ToolResult();
        result.setSuccess(true);
        result.setToolUseId(toolUseId);
        result.setContent(content);
        return result;
    }

    public static ToolResult error(String message) {
        ToolResult result = new ToolResult();
        result.setSuccess(false);
        result.setContent("Error: " + message);
        return result;
    }
}
