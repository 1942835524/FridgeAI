package com.fridgeai.tools;

import com.fridgeai.agent.ToolHandler;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import com.fridgeai.entity.Recipe;
import com.fridgeai.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class RecipeSearchTool implements ToolHandler {

    @Autowired
    private RecipeService recipeService;

    @Override
    public String getName() {
        return "search_recipes";
    }

    @Override
    public String getDescription() {
        return "根据食材列表搜索推荐食谱，返回匹配的菜谱及其营养信息";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "ingredients", Map.of(
                        "type", "array",
                        "items", Map.of("type", "string"),
                        "description", "用户现有的食材列表"
                    ),
                    "max_calories", Map.of(
                        "type", "integer",
                        "description", "最大热量限制(kcal)"
                    )
                ),
                "required", List.of("ingredients")
            ))
            .build();
    }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        @SuppressWarnings("unchecked")
        List<String> ingredients = (List<String>) input.get("ingredients");
        Integer maxCalories = input.containsKey("max_calories")
            ? ((Number) input.get("max_calories")).intValue() : null;

        List<Recipe> recipes = recipeService.searchByIngredients(ingredients, maxCalories);

        if (recipes.isEmpty()) {
            return ToolResult.success("没有找到匹配的食谱，建议尝试其他食材组合。");
        }

        StringBuilder sb = new StringBuilder("为您推荐以下食谱：\n\n");
        for (int i = 0; i < recipes.size(); i++) {
            Recipe r = recipes.get(i);
            sb.append(String.format("%d. %s\n   热量: %dkcal | 蛋白质: %sg | 碳水: %sg | 脂肪: %sg\n",
                i + 1, r.getName(), r.getCalories(), r.getProtein(), r.getCarbs(), r.getFat()));
            sb.append(String.format("   烹饪时间: %d分钟 | 难度: %s\n",
                r.getCookTimeMin(), difficultyToChinese(r.getDifficulty())));
            sb.append(String.format("   食材: %s\n\n", r.getIngredients()));
        }

        return ToolResult.success(sb.toString());
    }

    private String difficultyToChinese(int difficulty) {
        return switch (difficulty) {
            case 1 -> "简单";
            case 2 -> "中等";
            case 3 -> "较难";
            default -> "未知";
        };
    }
}
