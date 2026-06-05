package com.fridgeai.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fridgeai.entity.FridgeConsumption;
import com.fridgeai.entity.FridgeItem;
import com.fridgeai.entity.GroceryPurchase;
import com.fridgeai.mapper.FridgeConsumptionMapper;
import com.fridgeai.mapper.FridgeItemMapper;
import com.fridgeai.mapper.GroceryPurchaseMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class FridgeService {

    @Autowired
    private FridgeItemMapper fridgeItemMapper;

    @Autowired
    private GroceryPurchaseMapper purchaseMapper;

    @Autowired
    private FridgeConsumptionMapper consumptionMapper;

    /**
     * 查询用户家中活跃的食材
     */
    public List<FridgeItem> queryActiveItems(Long userId, String category) {
        QueryWrapper<FridgeItem> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("status", "active");
        if (category != null && !"all".equals(category)) {
            wrapper.eq("category", category);
        }
        wrapper.orderByAsc("expire_date");
        return fridgeItemMapper.selectList(wrapper);
    }

    /**
     * 查询即将过期的食材
     */
    public List<FridgeItem> getExpiringItems(Long userId, int days) {
        QueryWrapper<FridgeItem> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("status", "active")
               .le("expire_date", LocalDate.now().plusDays(days))
               .orderByAsc("expire_date");
        return fridgeItemMapper.selectList(wrapper);
    }

    /**
     * 批量添加食材入库
     */
    @Transactional
    public Long batchAddItems(Long userId, List<Map<String, Object>> items, String source) {
        GroceryPurchase purchase = new GroceryPurchase();
        purchase.setUserId(userId);
        purchase.setPurchaseDate(LocalDate.now());
        purchase.setSource(source);
        purchase.setItemCount(items.size());
        purchaseMapper.insert(purchase);

        for (Map<String, Object> item : items) {
            FridgeItem fridgeItem = new FridgeItem();
            fridgeItem.setUserId(userId);
            fridgeItem.setIngredientName(String.valueOf(item.get("name")));
            fridgeItem.setQuantity(new BigDecimal(String.valueOf(item.get("quantity"))));
            fridgeItem.setUnit(String.valueOf(item.getOrDefault("unit", "个")));
            fridgeItem.setCategory(String.valueOf(item.getOrDefault("category", "其他")));
            fridgeItem.setPurchaseDate(LocalDate.now());
            fridgeItem.setStatus("active");
            fridgeItem.setSourceId(purchase.getId());

            int expireDays = getExpireDaysByCategory(fridgeItem.getCategory());
            fridgeItem.setExpireDate(LocalDate.now().plusDays(expireDays));

            fridgeItemMapper.insert(fridgeItem);
        }

        log.info("Batch added {} items for user {}, purchaseId={}", items.size(), userId, purchase.getId());
        return purchase.getId();
    }

    /**
     * 消耗食材（同时写入 fridge_consumption 记录）
     */
    @Transactional
    public void consumeItem(Long fridgeItemId, BigDecimal quantityUsed, String dishName, Long mealRecordId) {
        FridgeItem item = fridgeItemMapper.selectById(fridgeItemId);
        if (item == null) {
            throw new RuntimeException("食材不存在: " + fridgeItemId);
        }

        BigDecimal remaining = item.getQuantity().subtract(quantityUsed);
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            item.setQuantity(BigDecimal.ZERO);
            item.setStatus("consumed");
        } else {
            item.setQuantity(remaining);
        }
        fridgeItemMapper.updateById(item);

        // 写入消耗记录
        FridgeConsumption consumption = new FridgeConsumption();
        consumption.setFridgeItemId(fridgeItemId);
        consumption.setQuantityUsed(quantityUsed);
        consumption.setUsedFor(dishName);
        consumption.setMealRecordId(mealRecordId);
        consumptionMapper.insert(consumption);

        log.info("Consumed {} of {} for {}", quantityUsed, item.getIngredientName(), dishName);
    }

    private int getExpireDaysByCategory(String category) {
        return switch (category) {
            case "蔬菜" -> 5;
            case "水果" -> 7;
            case "肉类" -> 3;
            case "蛋奶" -> 14;
            case "粮油" -> 180;
            case "调味品" -> 365;
            default -> 7;
        };
    }
}
