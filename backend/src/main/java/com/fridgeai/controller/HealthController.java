package com.fridgeai.controller;

import com.fridgeai.common.ApiResult;
import com.fridgeai.entity.MealRecord;
import com.fridgeai.entity.UserHealthProfile;
import com.fridgeai.service.HealthService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Autowired
    private HealthService healthService;

    @PostMapping("/goal")
    public ApiResult<?> setGoal(@RequestBody GoalRequest request) {
        healthService.setGoal(request.getUserId(), request.getGoal(), request.getDailyCalTarget());
        return ApiResult.success("健康目标已更新");
    }

    @GetMapping("/goal")
    public ApiResult<UserHealthProfile> getGoal(@RequestParam Long userId) {
        return ApiResult.success(healthService.getGoal(userId));
    }

    @PostMapping("/meal/log")
    public ApiResult<?> logMeal(@RequestBody MealLogRequest request) {
        healthService.logMeal(request.getUserId(), request.getMealType(),
            request.getDishName(), request.getCalories());
        return ApiResult.success("饮食记录已保存");
    }

    @GetMapping("/meal/today")
    public ApiResult<List<MealRecord>> getTodayMeals(@RequestParam Long userId) {
        return ApiResult.success(healthService.getTodayMeals(userId));
    }

    @GetMapping("/meal/today/calories")
    public ApiResult<Integer> getTodayCalories(@RequestParam Long userId) {
        return ApiResult.success(healthService.getTodayCalories(userId));
    }

    @Data
    public static class GoalRequest {
        private Long userId;
        private String goal;
        private Integer dailyCalTarget;
    }

    @Data
    public static class MealLogRequest {
        private Long userId;
        private String mealType;
        private String dishName;
        private Integer calories;
    }
}
