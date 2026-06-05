package com.fridgeai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_health_profile")
public class UserHealthProfile {

    @TableId(type = IdType.AUTO)
    private Long userId;
    private String goal;            // lose_fat / gain_muscle / maintain
    private Integer dailyCalTarget;
    private Integer proteinTarget;
    private Integer carbTarget;
    private Integer fatTarget;
    private Integer heightCm;
    private BigDecimal weightKg;
    private Integer familySize;
    private String allergies;       // JSON
    private String tastePreferences; // JSON
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
