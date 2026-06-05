package com.fridgeai.tools;

import com.fridgeai.agent.ToolHandler;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import com.fridgeai.service.FridgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
public class ConsumeIngredientTool implements ToolHandler {

    @Autowired
    private FridgeService fridgeService;

    @Override
    public String getName() {
        return "consume_ingredients";
    }

    @Override
    public String getDescription() {
        return "做饭时消耗家中食材，自动扣减库存";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "items", Map.of(
                        "type", "array",
                        "description", "消耗的食材列表",
                        "items", Map.of(
                            "type", "object",
                            "properties", Map.of(
                                "fridge_item_id", Map.of("type", "integer", "description", "库存食材ID"),
                                "quantity", Map.of("type", "number", "description", "消耗数量")
                            )
                        )
                    ),
                    "dish_name", Map.of(
                        "type", "string",
                        "description", "做了什么菜"
                    )
                ),
                "required", List.of("items")
            ))
            .build();
    }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) input.get("items");
        String dishName = (String) input.get("dish_name");

        int consumed = 0;
        for (Map<String, Object> item : items) {
            Long fridgeItemId = ((Number) item.get("fridge_item_id")).longValue();
            BigDecimal quantity = new BigDecimal(String.valueOf(item.get("quantity")));
            fridgeService.consumeItem(fridgeItemId, quantity, dishName, null);
            consumed++;
        }

        return ToolResult.success(String.format("已为「%s」消耗 %d 种食材，库存已更新。", dishName, consumed));
    }
}
