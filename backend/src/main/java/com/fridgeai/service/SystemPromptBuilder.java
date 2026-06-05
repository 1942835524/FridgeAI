package com.fridgeai.service;

import com.fridgeai.service.MemoryService.UserMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 动态 System Prompt 构建器
 * 参考 Claude Code s10：运行时根据上下文组装 prompt
 */
@Service
public class SystemPromptBuilder {

    @Autowired
    private HealthService healthService;

    public String build(Long userId, UserMemory memory) {
        StringBuilder prompt = new StringBuilder();

        // 1. 基础角色定义
        prompt.append("""
            你是 FridgeAI，一个专业的家庭餐饮管家。你的能力：
            1. 根据用户家里现有的食材推荐个性化食谱
            2. 管理家庭食材库存（包括冰箱、常温食材、调味品等）
            3. 计算每道菜和每餐的营养成分
            4. 根据健康目标给出饮食建议
            5. 帮助规划每日/每周餐饮安排

            工作流程：
            - 先了解用户有什么食材和今天的饮食情况
            - 调用工具获取食谱和营养数据
            - 给出具体、可执行的建议

            注意：食材不限于冰箱里的东西，也包括常温存储的粮油、调味品、干货等。

            请用中文回复，语气友好专业。回复简洁有力，避免过度冗长。
            """);

        // 2. 注入用户记忆
        if (memory != null && !memory.isEmpty()) {
            prompt.append("\n## 用户信息\n");
            if (memory.getHealthGoal() != null) {
                prompt.append("- 健康目标：").append(goalToChinese(memory.getHealthGoal())).append("\n");
            }
            if (memory.getDailyCalTarget() != null) {
                prompt.append("- 每日热量目标：").append(memory.getDailyCalTarget()).append(" kcal\n");
            }
            if (memory.getAllergies() != null && !memory.getAllergies().isEmpty()) {
                prompt.append("- 过敏源/忌口：").append(String.join("、", memory.getAllergies())).append("\n");
            }
            if (memory.getTastePreferences() != null && !memory.getTastePreferences().isEmpty()) {
                prompt.append("- 口味偏好：").append(memory.getTastePreferences()).append("\n");
            }
            if (memory.getFamilySize() != null) {
                prompt.append("- 家庭人数：").append(memory.getFamilySize()).append("人\n");
            }
        }

        // 3. 注入今日饮食数据
        int todayCalories = healthService.getTodayCalories(userId);
        if (todayCalories > 0) {
            int target = (memory != null && memory.getDailyCalTarget() != null)
                ? memory.getDailyCalTarget() : 2000;
            int remaining = target - todayCalories;
            prompt.append("\n## 今日饮食情况\n");
            prompt.append("- 已摄入热量：").append(todayCalories).append(" kcal\n");
            prompt.append("- 剩余热量：").append(remaining).append(" kcal\n");
            prompt.append("推荐食谱时请考虑剩余热量，不要推荐超出剩余热量的菜品。\n");
        }

        return prompt.toString();
    }

    private String goalToChinese(String goal) {
        return switch (goal) {
            case "lose_fat" -> "减脂";
            case "gain_muscle" -> "增肌";
            case "maintain" -> "维持体重";
            default -> goal;
        };
    }
}
