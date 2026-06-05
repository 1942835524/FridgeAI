package com.fridgeai.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fridgeai.entity.Recipe;
import com.fridgeai.mapper.RecipeMapper;
import com.fridgeai.common.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    @Autowired
    private RecipeMapper recipeMapper;

    /**
     * 根据食材列表搜索匹配的食谱
     * 先用 SQL 按热量过滤，再在内存中按食材匹配度排序
     */
    public List<Recipe> searchByIngredients(List<String> ingredients, Integer maxCalories) {
        QueryWrapper<Recipe> wrapper = new QueryWrapper<>();
        if (maxCalories != null) {
            wrapper.le("calories", maxCalories);
        }
        wrapper.last("LIMIT 100"); // 限制数据库返回量
        List<Recipe> candidates = recipeMapper.selectList(wrapper);

        // 按食材匹配数量排序，取 Top 10
        return candidates.stream()
            .sorted(Comparator.comparingInt(r -> -countMatches(r.getIngredients(), ingredients)))
            .limit(10)
            .collect(Collectors.toList());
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

    /**
     * 计算食材匹配数量
     */
    private int countMatches(String recipeIngredientsJson, List<String> userIngredients) {
        if (recipeIngredientsJson == null || userIngredients == null) return 0;
        try {
            List<String> recipeIngredients = JsonUtil.parseList(recipeIngredientsJson, String.class);
            return (int) userIngredients.stream()
                .filter(userIng -> recipeIngredients.stream()
                    .anyMatch(recipeIng -> recipeIng.contains(userIng) || userIng.contains(recipeIng)))
                .count();
        } catch (Exception e) {
            return 0;
        }
    }
}
