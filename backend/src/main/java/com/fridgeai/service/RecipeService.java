package com.fridgeai.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fridgeai.entity.Recipe;
import com.fridgeai.mapper.RecipeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecipeService {

    @Autowired
    private RecipeMapper recipeMapper;

    /**
     * 根据食材列表搜索匹配的食谱
     * 使用 JSON_CONTAINS 精确匹配 + LIKE 模糊匹配兜底
     */
    public List<Recipe> searchByIngredients(List<String> ingredients, Integer maxCalories) {
        if (ingredients == null || ingredients.isEmpty()) {
            return searchByCalories(maxCalories, 10);
        }

        QueryWrapper<Recipe> wrapper = new QueryWrapper<>();
        if (maxCalories != null) {
            wrapper.le("calories", maxCalories);
        }

        // 构建匹配条件：JSON_CONTAINS 精确匹配 OR LIKE 模糊匹配
        // 计算匹配分数
        StringBuilder scoreExpr = new StringBuilder("(");
        for (int i = 0; i < ingredients.size(); i++) {
            String ing = ingredients.get(i);
            if (i > 0) scoreExpr.append(" + ");
            // JSON_CONTAINS 精确匹配（中文食材）
            scoreExpr.append("IF(JSON_CONTAINS(ingredients, JSON_QUOTE('")
                .append(ing).append("')), 2, 0)");
            // LIKE 模糊匹配（支持部分匹配）
            scoreExpr.append(" + IF(ingredients LIKE '%")
                .append(ing).append("%', 1, 0)");
        }
        scoreExpr.append(")");

        wrapper.select("*", scoreExpr + " as match_count");
        wrapper.gt(scoreExpr.toString(), 0);
        wrapper.orderByDesc(scoreExpr.toString());
        wrapper.last("LIMIT 10");

        return recipeMapper.selectList(wrapper);
    }

    /**
     * 按热量搜索
     */
    public List<Recipe> searchByCalories(Integer maxCalories, int limit) {
        QueryWrapper<Recipe> wrapper = new QueryWrapper<>();
        if (maxCalories != null) {
            wrapper.le("calories", maxCalories);
        }
        wrapper.last("LIMIT " + limit);
        return recipeMapper.selectList(wrapper);
    }

    /**
     * 根据标签搜索食谱
     */
    public List<Recipe> searchByTag(String tag) {
        QueryWrapper<Recipe> wrapper = new QueryWrapper<>();
        wrapper.like("tags", tag);
        wrapper.last("LIMIT 20");
        return recipeMapper.selectList(wrapper);
    }

    /**
     * 获取食谱详情
     */
    public Recipe getById(Long id) {
        return recipeMapper.selectById(id);
    }
}
