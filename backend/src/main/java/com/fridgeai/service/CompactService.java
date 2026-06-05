package com.fridgeai.service;

import com.fridgeai.agent.model.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 上下文压缩服务
 * 参考 Claude Code s08：三层压缩管道
 */
@Service
@Slf4j
public class CompactService {

    private static final int MAX_MESSAGES = 50;
    private static final int KEEP_RECENT = 3;

    public List<Message> compactIfNeeded(List<Message> messages) {
        // 第一层：压缩过大的工具结果
        toolResultBudget(messages);
        // 第二层：截断过多的消息
        messages = snipCompact(messages);
        // 第三层：替换旧的工具结果为占位符
        microCompact(messages);
        return messages;
    }

    /**
     * 第一层：工具结果预算 — 截断过大的工具结果
     */
    private void toolResultBudget(List<Message> messages) {
        for (Message msg : messages) {
            if (msg.isToolResults()) {
                msg.getContent().forEach(block -> {
                    if ("tool_result".equals(block.getType()) && block.getText() != null
                            && block.getText().length() > 5000) {
                        String full = block.getText();
                        block.setText(full.substring(0, 2000) +
                            "\n...[结果过长已截断，共" + full.length() + "字符]");
                    }
                });
            }
        }
    }

    /**
     * 第二层：消息截断 — 保留前3条 + 最近N条
     */
    private List<Message> snipCompact(List<Message> messages) {
        if (messages.size() <= MAX_MESSAGES) {
            return messages;
        }
        List<Message> result = new ArrayList<>();
        result.addAll(messages.subList(0, 3));
        result.add(Message.user("[已压缩 " + (messages.size() - MAX_MESSAGES) + " 条历史消息]"));
        result.addAll(messages.subList(messages.size() - MAX_MESSAGES + 4, messages.size()));
        log.info("Snip compact: {} -> {} messages", messages.size(), result.size());
        return result;
    }

    /**
     * 第三层：微压缩 — 旧的工具结果替换为占位符
     */
    private void microCompact(List<Message> messages) {
        int toolResultCount = 0;
        for (Message msg : messages) {
            if (msg.isToolResults()) toolResultCount++;
        }
        if (toolResultCount <= KEEP_RECENT) return;

        int replaced = 0;
        for (Message msg : messages) {
            if (msg.isToolResults() && replaced < toolResultCount - KEEP_RECENT) {
                msg.getContent().forEach(block -> {
                    if ("tool_result".equals(block.getType()) && block.getText() != null
                            && block.getText().length() > 100) {
                        block.setText("[早期工具结果已压缩]");
                    }
                });
                replaced++;
            }
        }
    }
}
