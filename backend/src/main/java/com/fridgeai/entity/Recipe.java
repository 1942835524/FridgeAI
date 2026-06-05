package com.fridgeai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("recipe")
public class Recipe {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer calories;
    private BigDecimal protein;
    private BigDecimal carbs;
    private BigDecimal fat;
    private Integer cookTimeMin;
    private Integer difficulty;     // 1-简单 2-中等 3-较难
    private String ingredients;     // JSON 数组
    private String steps;           // JSON 数组
    private String tags;            // JSON 数组
    private LocalDateTime createdAt;
}
