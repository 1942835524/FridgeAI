package com.fridgeai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("fridge_consumption")
public class FridgeConsumption {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fridgeItemId;
    private BigDecimal quantityUsed;
    private String usedFor;
    private Long mealRecordId;
    private LocalDateTime consumedAt;
}
