package com.fridgeai.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fridgeai.entity.MealRecord;
import com.fridgeai.entity.UserHealthProfile;
import com.fridgeai.mapper.MealRecordMapper;
import com.fridgeai.mapper.UserHealthProfileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class HealthService {

    @Autowired
    private UserHealthProfileMapper profileMapper;

    @Autowired
    private MealRecordMapper mealRecordMapper;

    /**
     * 设置或更新健康目标
     */
    public void setGoal(Long userId, String goal, Integer dailyCalTarget) {
        UserHealthProfile profile = profileMapper.selectById(userId);
        if (profile == null) {
            profile = new UserHealthProfile();
            profile.setUserId(userId);
            profile.setGoal(goal);
            profile.setDailyCalTarget(dailyCalTarget);
            profileMapper.insert(profile);
        } else {
            profile.setGoal(goal);
            profile.setDailyCalTarget(dailyCalTarget);
            profileMapper.updateById(profile);
        }
    }

    /**
     * 获取健康目标
     */
    public UserHealthProfile getGoal(Long userId) {
        return profileMapper.selectById(userId);
    }

    /**
     * 记录饮食
     */
    public void logMeal(Long userId, String mealType, String dishName, Integer calories) {
        MealRecord record = new MealRecord();
        record.setUserId(userId);
        record.setMealType(mealType);
        record.setDishName(dishName);
        record.setCalories(calories);
        record.setRecordDate(LocalDate.now());
        mealRecordMapper.insert(record);
    }

    /**
     * 获取今日饮食记录
     */
    public List<MealRecord> getTodayMeals(Long userId) {
        QueryWrapper<MealRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("record_date", LocalDate.now())
               .orderByAsc("meal_type");
        return mealRecordMapper.selectList(wrapper);
    }

    /**
     * 获取今日已摄入总热量
     */
    public int getTodayCalories(Long userId) {
        List<MealRecord> meals = getTodayMeals(userId);
        return meals.stream().mapToInt(m -> m.getCalories() != null ? m.getCalories() : 0).sum();
    }
}
