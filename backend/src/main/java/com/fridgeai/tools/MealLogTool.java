package com.fridgeai.tools;

import com.fridgeai.agent.ToolHandler;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import com.fridgeai.service.HealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class MealLogTool implements ToolHandler {

    @Autowired
    private HealthService healthService;

    @Override
    public String getName() {
        return "log_meal";
    }

    @Override
    public String getDescription() {
        return "记录用户的一餐饮食，包括餐次、菜品名称和热量";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "meal_type", Map.of(
                        "type", "string",
                        "enum", List.of("breakfast", "lunch", "dinner", "snack"),
                        "description", "餐次"
                    ),
                    "dish_name", Map.of(
                        "type", "string",
                        "description", "菜品名称"
                    ),
                    "calories", Map.of(
                        "type", "integer",
                        "description", "热量(kcal)"
                    )
                ),
                "required", List.of("meal_type", "dish_name", "calories")
            ))
            .build();
    }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        String mealType = (String) input.get("meal_type");
        String dishName = (String) input.get("dish_name");
        Integer calories = ((Number) input.get("calories")).intValue();

        healthService.logMeal(context.getUserId(), mealType, dishName, calories);

        int todayTotal = healthService.getTodayCalories(context.getUserId());
        return ToolResult.success(String.format(
            "已记录%s：%s（%dkcal）。今日已摄入 %dkcal。",
            mealTypeToChinese(mealType), dishName, calories, todayTotal));
    }

    private String mealTypeToChinese(String type) {
        return switch (type) {
            case "breakfast" -> "早餐";
            case "lunch" -> "午餐";
            case "dinner" -> "晚餐";
            case "snack" -> "加餐";
            default -> type;
        };
    }
}
