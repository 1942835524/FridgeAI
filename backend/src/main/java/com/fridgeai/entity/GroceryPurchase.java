package com.fridgeai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("grocery_purchase")
public class GroceryPurchase {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate purchaseDate;
    private String source;          // receipt / photo / manual
    private String receiptImage;
    private String rawText;
    private Integer itemCount;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}
