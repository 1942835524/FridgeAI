package com.fridgeai.agent.model;

import lombok.Data;

import java.util.Map;

@Data
public class ToolUseBlock {

    private String id;
    private String name;
    private Map<String, Object> input;
}
