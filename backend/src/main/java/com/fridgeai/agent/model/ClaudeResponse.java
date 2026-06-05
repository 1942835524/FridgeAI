package com.fridgeai.agent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fridgeai.common.JsonUtil;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaudeResponse {

    private String id;
    private String model;
    private String role;

    @JsonProperty("content")
    private List<ContentBlock> content;

    @JsonProperty("stop_reason")
    private StopReason stopReason;

    public List<ContentBlock> getTextBlocks() {
        return content.stream()
            .filter(c -> "text".equals(c.getType()))
            .collect(Collectors.toList());
    }

    public String getTextContent() {
        return getTextBlocks().stream()
            .map(ContentBlock::getText)
            .collect(Collectors.joining());
    }

    public List<ToolUseBlock> getToolUses() {
        return content.stream()
            .filter(c -> "tool_use".equals(c.getType()))
            .map(c -> {
                ToolUseBlock block = new ToolUseBlock();
                block.setId(c.getId());
                block.setName(c.getName());
                Map<String, Object> inputMap;
                if (c.getInput() instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) c.getInput();
                    inputMap = m;
                } else {
                    inputMap = JsonUtil.toMap(JsonUtil.toJson(c.getInput()));
                }
                block.setInput(inputMap);
                return block;
            })
            .collect(Collectors.toList());
    }

    public static ClaudeResponse fromJson(String json) {
        return JsonUtil.fromJson(json, ClaudeResponse.class);
    }
}
