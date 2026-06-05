package com.fridgeai.agent.model;

import lombok.Data;

@Data
public class ContentBlock {

    private String type;    // "text" / "tool_use" / "tool_result" / "image"
    private String text;
    private String id;
    private String name;
    private Object input;
    private Object source;  // image source

    public static ContentBlock text(String text) {
        ContentBlock block = new ContentBlock();
        block.setType("text");
        block.setText(text);
        return block;
    }

    public static ContentBlock toolUse(String id, String name, Object input) {
        ContentBlock block = new ContentBlock();
        block.setType("tool_use");
        block.setId(id);
        block.setName(name);
        block.setInput(input);
        return block;
    }

    public static ContentBlock toolResult(String toolUseId, String content) {
        ContentBlock block = new ContentBlock();
        block.setType("tool_result");
        block.setId(toolUseId);
        block.setText(content);
        return block;
    }
}
