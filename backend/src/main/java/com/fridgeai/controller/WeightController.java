package com.fridgeai.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fridgeai.common.ApiResult;
import com.fridgeai.entity.WeightRecord;
import com.fridgeai.mapper.WeightRecordMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/weight")
public class WeightController {

    @Autowired
    private WeightRecordMapper weightRecordMapper;

    @PostMapping("/log")
    public ApiResult<?> logWeight(@RequestBody WeightLogRequest request) {
        QueryWrapper<WeightRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", request.getUserId())
               .eq("record_date", LocalDate.now());
        WeightRecord existing = weightRecordMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setWeightKg(BigDecimal.valueOf(request.getWeightKg()));
            weightRecordMapper.updateById(existing);
        } else {
            WeightRecord record = new WeightRecord();
            record.setUserId(request.getUserId());
            record.setWeightKg(BigDecimal.valueOf(request.getWeightKg()));
            record.setRecordDate(LocalDate.now());
            weightRecordMapper.insert(record);
        }
        return ApiResult.success("体重已记录");
    }

    @GetMapping("/trend")
    public ApiResult<List<WeightRecord>> getTrend(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "7") int days) {
        QueryWrapper<WeightRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .orderByDesc("record_date")
               .last("LIMIT " + days);
        return ApiResult.success(weightRecordMapper.selectList(wrapper));
    }

    @Data
    public static class WeightLogRequest {
        private Long userId;
        private double weightKg;
    }
}
