package com.fridgeai.agent.model;

import com.fridgeai.common.JsonUtil;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class Message {

    private String role;            // "user" / "assistant"
    private List<ContentBlock> content;

    public static Message user(String text) {
        Message msg = new Message();
        msg.setRole("user");
        msg.setContent(List.of(ContentBlock.text(text)));
        return msg;
    }

    public static Message user(List<ContentBlock> content) {
        Message msg = new Message();
        msg.setRole("user");
        msg.setContent(content);
        return msg;
    }

    public static Message assistant(List<ContentBlock> content) {
        Message msg = new Message();
        msg.setRole("assistant");
        msg.setContent(content);
        return msg;
    }

    public boolean isToolResults() {
        return content != null && content.stream()
            .anyMatch(c -> "tool_result".equals(c.getType()));
    }

    /**
     * 转换为 OpenAI 兼容格式
     */
    public Map<String, Object> toOpenAiFormat() {
        Map<String, Object> map = new HashMap<>();

        // 判断是否是 tool_result 消息
        boolean isToolResult = content.stream()
            .anyMatch(c -> "tool_result".equals(c.getType()));

        if (isToolResult) {
            // OpenAI 格式：每条 tool_result 是独立的 message
            // 这里只取第一条（AgentService 中已经拆分）
            ContentBlock block = content.stream()
                .filter(c -> "tool_result".equals(c.getType()))
                .findFirst().orElse(content.get(0));
            map.put("role", "tool");
            map.put("tool_call_id", block.getId());
            map.put("content", block.getText() != null ? block.getText() : "");
            return map;
        }

        map.put("role", role);

        // 检查是否有 tool_use
        boolean hasToolUse = content.stream()
            .anyMatch(c -> "tool_use".equals(c.getType()));

        if (hasToolUse) {
            // assistant 消息带 tool_calls
            String textContent = content.stream()
                .filter(c -> "text".equals(c.getType()))
                .map(ContentBlock::getText)
                .findFirst().orElse("");
            map.put("content", textContent);

            List<Map<String, Object>> toolCalls = new ArrayList<>();
            for (ContentBlock block : content) {
                if ("tool_use".equals(block.getType())) {
                    Map<String, Object> tc = new HashMap<>();
                    tc.put("id", block.getId());
                    tc.put("type", "function");
                    tc.put("function", Map.of(
                        "name", block.getName(),
                        "arguments", JsonUtil.toJson(block.getInput())
                    ));
                    toolCalls.add(tc);
                }
            }
            map.put("tool_calls", toolCalls);
        } else {
            // 普通文本消息
            String textContent = content.stream()
                .map(ContentBlock::getText)
                .filter(t -> t != null)
                .reduce("", (a, b) -> a + b);
            map.put("content", textContent);
        }

        return map;
    }

    // 保留旧方法兼容
    public Map<String, Object> toApiFormat() {
        return toOpenAiFormat();
    }
}
