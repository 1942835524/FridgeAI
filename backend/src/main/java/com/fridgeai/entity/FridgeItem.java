package com.fridgeai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("fridge_item")
public class FridgeItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String ingredientName;
    private BigDecimal quantity;
    private String unit;
    private String category;
    private LocalDate purchaseDate;
    private LocalDate expireDate;
    private String status;          // active / consumed / expired
    private Long sourceId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
