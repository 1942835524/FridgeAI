package com.fridgeai.tools;

import com.fridgeai.agent.ToolHandler;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import com.fridgeai.entity.Recipe;
import com.fridgeai.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class RecipeSearchTool implements ToolHandler {

    @Autowired
    private RecipeService recipeService;

    /** 常见英文食材 → 中文映射 */
    private static final Map<String, String> EN_TO_CN = Map.ofEntries(
        Map.entry("tomato", "西红柿"),
        Map.entry("egg", "鸡蛋"),
        Map.entry("eggs", "鸡蛋"),
        Map.entry("chicken", "鸡肉"),
        Map.entry("chicken breast", "鸡胸肉"),
        Map.entry("pork", "猪肉"),
        Map.entry("beef", "牛肉"),
        Map.entry("fish", "鱼"),
        Map.entry("shrimp", "虾"),
        Map.entry("tofu", "豆腐"),
        Map.entry("rice", "米饭"),
        Map.entry("noodle", "面条"),
        Map.entry("noodles", "面条"),
        Map.entry("potato", "土豆"),
        Map.entry("carrot", "胡萝卜"),
        Map.entry("cucumber", "黄瓜"),
        Map.entry("pepper", "青椒"),
        Map.entry("garlic", "大蒜"),
        Map.entry("ginger", "姜"),
        Map.entry("onion", "洋葱"),
        Map.entry("mushroom", "蘑菇"),
        Map.entry("broccoli", "西兰花"),
        Map.entry("spinach", "菠菜"),
        Map.entry("cabbage", "白菜"),
        Map.entry("eggplant", "茄子"),
        Map.entry("corn", "玉米"),
        Map.entry("milk", "牛奶"),
        Map.entry("cheese", "奶酪"),
        Map.entry("butter", "黄油"),
        Map.entry("oil", "食用油"),
        Map.entry("salt", "盐"),
        Map.entry("sugar", "糖"),
        Map.entry("soy sauce", "生抽"),
        Map.entry("vinegar", "醋"),
        Map.entry("sesame", "芝麻"),
        Map.entry("peanut", "花生"),
        Map.entry("walnut", "核桃"),
        Map.entry("apple", "苹果"),
        Map.entry("banana", "香蕉"),
        Map.entry("orange", "橙子"),
        Map.entry("lemon", "柠檬"),
        Map.entry("avocado", "牛油果")
    );

    @Override
    public String getName() {
        return "search_recipes";
    }

    @Override
    public String getDescription() {
        return "根据食材列表搜索推荐食谱。ingredients 参数必须使用中文食材名称。";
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
                        "description", "食材列表（中文名称，如：西红柿、鸡蛋）"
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
        List<String> rawIngredients = (List<String>) input.get("ingredients");
        Integer maxCalories = input.containsKey("max_calories")
            ? ((Number) input.get("max_calories")).intValue() : null;

        // 自动翻译英文食材为中文
        List<String> ingredients = new ArrayList<>();
        for (String ing : rawIngredients) {
            String lower = ing.toLowerCase().trim();
            ingredients.add(EN_TO_CN.getOrDefault(lower, lower));
        }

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
