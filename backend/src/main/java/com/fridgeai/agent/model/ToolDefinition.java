package com.fridgeai.agent.model;

import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
public class ToolDefinition {

    private String name;
    private String description;
    private Map<String, Object> inputSchema;

    /**
     * OpenAI function calling 格式
     */
    public Map<String, Object> toOpenAiFormat() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "function");
        map.put("function", Map.of(
            "name", name,
            "description", description,
            "parameters", inputSchema
        ));
        return map;
    }

    // 保留旧方法兼容
    public Map<String, Object> toApiFormat() {
        return toOpenAiFormat();
    }
}
