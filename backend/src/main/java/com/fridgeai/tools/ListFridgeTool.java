package com.fridgeai.tools;

import com.fridgeai.agent.ToolHandler;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import com.fridgeai.entity.FridgeItem;
import com.fridgeai.service.FridgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ListFridgeTool implements ToolHandler {

    @Autowired
    private FridgeService fridgeService;

    @Override
    public String getName() {
        return "list_fridge";
    }

    @Override
    public String getDescription() {
        return "查看家中食材库存，支持按分类筛选和临期查询";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "category", Map.of(
                        "type", "string",
                        "description", "按分类筛选：蔬菜/水果/肉类/蛋奶/粮油/调味品/all（全部）",
                        "default", "all"
                    ),
                    "expiring_days", Map.of(
                        "type", "integer",
                        "description", "查询N天内过期的食材，0表示不过滤",
                        "default", 0
                    )
                ),
                "required", List.of()
            ))
            .build();
    }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        String category = (String) input.getOrDefault("category", "all");
        Integer expiringDays = input.containsKey("expiring_days")
            ? ((Number) input.get("expiring_days")).intValue() : 0;

        List<FridgeItem> items;
        if (expiringDays > 0) {
            items = fridgeService.getExpiringItems(context.getUserId(), expiringDays);
        } else {
            items = fridgeService.queryActiveItems(context.getUserId(), category);
        }

        if (items.isEmpty()) {
            return ToolResult.success("家里没有" + ("all".equals(category) ? "" : category) + "食材了，建议去采购。");
        }

        // 按分类分组展示
        Map<String, List<FridgeItem>> grouped = items.stream()
            .collect(Collectors.groupingBy(FridgeItem::getCategory));

        StringBuilder sb = new StringBuilder("当前食材库存：\n");
        for (Map.Entry<String, List<FridgeItem>> entry : grouped.entrySet()) {
            sb.append("\n【").append(entry.getKey()).append("】\n");
            for (FridgeItem item : entry.getValue()) {
                sb.append(String.format("  - %s: %s%s", item.getIngredientName(),
                    item.getQuantity(), item.getUnit()));
                if (item.getExpireDate() != null) {
                    long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), item.getExpireDate());
                    if (daysLeft <= 3) {
                        sb.append(" ⚠️ ").append(daysLeft).append("天后过期");
                    }
                }
                sb.append("\n");
            }
        }

        return ToolResult.success(sb.toString());
    }
}
