package com.fridgeai.tools;

import com.fridgeai.agent.ClaudeClient;
import com.fridgeai.agent.ToolHandler;
import com.fridgeai.agent.model.ClaudeResponse;
import com.fridgeai.agent.model.Message;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import com.fridgeai.common.JsonUtil;
import com.fridgeai.service.FridgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AddItemsManualTool implements ToolHandler {

    @Autowired
    private FridgeService fridgeService;

    @Autowired
    private ClaudeClient claudeClient;

    @Override
    public String getName() {
        return "add_items_manual";
    }

    @Override
    public String getDescription() {
        return "通过自然语言输入食材，如'买了3个西红柿、1盒鸡蛋'，解析后入库";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "text", Map.of(
                        "type", "string",
                        "description", "自然语言描述的食材，如'3个西红柿、1盒鸡蛋'"
                    )
                ),
                "required", List.of("text")
            ))
            .build();
    }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        String text = (String) input.get("text");

        // 用 Claude 解析自然语言
        String prompt = String.format("""
            将以下文本解析为食材 JSON 数组，每个元素包含：
            - name: 食材名称
            - quantity: 数量
            - unit: 单位（个/斤/克/盒/袋）
            - category: 分类（蔬菜/水果/肉类/蛋奶/粮油/调味品/其他）

            文本：%s

            只返回 JSON 数组。
            """, text);

        try {
            ClaudeResponse response = claudeClient.chat(
                "你是食材解析助手。只返回JSON数组。",
                List.of(Message.user(prompt)),
                List.of()
            );

            List<Map<String, Object>> items = JsonUtil.parseList(
                response.getTextContent().trim(), (Class<Map<String, Object>>) (Class<?>) Map.class);

            Long purchaseId = fridgeService.batchAddItems(context.getUserId(), items, "manual");
            return ToolResult.success(String.format("已入库 %d 种食材，采购记录ID: %d", items.size(), purchaseId));
        } catch (Exception e) {
            return ToolResult.error("解析食材失败: " + e.getMessage());
        }
    }
}
