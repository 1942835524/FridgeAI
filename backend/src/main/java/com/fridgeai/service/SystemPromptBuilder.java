package com.fridgeai.service;

import com.fridgeai.service.MemoryService.UserMemory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 动态 System Prompt 构建器
 * 模板从 resources/prompts/system-prompt.st 加载
 */
@Service
@Slf4j
public class SystemPromptBuilder {

    @Autowired
    private HealthService healthService;

    private String template;

    private String getTemplate() {
        if (template == null) {
            try {
                var resource = new ClassPathResource("prompts/system-prompt.st");
                template = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                log.error("Failed to load prompt template", e);
                template = "你是 FridgeAI，一个专业的家庭餐饮管家。{user_info}{calorie_info}";
            }
        }
        return template;
    }

    public String build(Long userId, UserMemory memory) {
        String userInfo = buildUserInfo(memory);
        String calorieInfo = buildCalorieInfo(userId, memory);

        return getTemplate()
            .replace("{user_info}", userInfo)
            .replace("{calorie_info}", calorieInfo);
    }

    private String buildUserInfo(UserMemory memory) {
        if (memory == null || memory.isEmpty()) return "";

        StringBuilder sb = new StringBuilder("\n## 用户信息\n");
        if (memory.getHealthGoal() != null) {
            sb.append("- 健康目标：").append(goalToChinese(memory.getHealthGoal())).append("\n");
        }
        if (memory.getDailyCalTarget() != null) {
            sb.append("- 每日热量目标：").append(memory.getDailyCalTarget()).append(" kcal\n");
        }
        if (memory.getAllergies() != null && !memory.getAllergies().isEmpty()) {
            sb.append("- 过敏源/忌口：").append(String.join("、", memory.getAllergies())).append("\n");
        }
        if (memory.getTastePreferences() != null && !memory.getTastePreferences().isEmpty()) {
            sb.append("- 口味偏好：").append(memory.getTastePreferences()).append("\n");
        }
        if (memory.getFamilySize() != null) {
            sb.append("- 家庭人数：").append(memory.getFamilySize()).append("人\n");
        }
        return sb.toString();
    }

    private String buildCalorieInfo(Long userId, UserMemory memory) {
        int todayCalories = healthService.getTodayCalories(userId);
        if (todayCalories <= 0) return "";

        int target = (memory != null && memory.getDailyCalTarget() != null)
            ? memory.getDailyCalTarget() : 2000;
        int remaining = target - todayCalories;

        return String.format("""
            \n## 今日饮食情况
            - 已摄入热量：%d kcal
            - 剩余热量：%d kcal
            推荐食谱时请考虑剩余热量，不要推荐超出剩余热量的菜品。
            """, todayCalories, remaining);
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
