package com.fridgeai.tools;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fridgeai.agent.ToolHandler;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.agent.model.ToolResult;
import com.fridgeai.common.AgentContext;
import com.fridgeai.entity.WeightRecord;
import com.fridgeai.mapper.WeightRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class WeightLogTool implements ToolHandler {

    @Autowired
    private WeightRecordMapper weightRecordMapper;

    @Override
    public String getName() {
        return "log_weight";
    }

    @Override
    public String getDescription() {
        return "记录用户体重，查询体重趋势";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "weight_kg", Map.of(
                        "type", "number",
                        "description", "体重(kg)"
                    ),
                    "action", Map.of(
                        "type", "string",
                        "enum", List.of("log", "trend"),
                        "description", "操作类型：log=记录体重，trend=查询趋势"
                    )
                ),
                "required", List.of("action")
            ))
            .build();
    }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        String action = (String) input.get("action");

        if ("log".equals(action)) {
            return logWeight(context, input);
        } else {
            return getTrend(context);
        }
    }

    private ToolResult logWeight(AgentContext context, Map<String, Object> input) {
        double weight = ((Number) input.get("weight_kg")).doubleValue();

        // 更新或插入
        QueryWrapper<WeightRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", context.getUserId())
               .eq("record_date", LocalDate.now());
        WeightRecord existing = weightRecordMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setWeightKg(BigDecimal.valueOf(weight));
            weightRecordMapper.updateById(existing);
        } else {
            WeightRecord record = new WeightRecord();
            record.setUserId(context.getUserId());
            record.setWeightKg(BigDecimal.valueOf(weight));
            record.setRecordDate(LocalDate.now());
            weightRecordMapper.insert(record);
        }

        return ToolResult.success(String.format("已记录今日体重：%.1fkg", weight));
    }

    private ToolResult getTrend(AgentContext context) {
        QueryWrapper<WeightRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", context.getUserId())
               .orderByDesc("record_date")
               .last("LIMIT 7");
        List<WeightRecord> records = weightRecordMapper.selectList(wrapper);

        if (records.isEmpty()) {
            return ToolResult.success("还没有体重记录，快来记录今天的体重吧！");
        }

        StringBuilder sb = new StringBuilder("最近体重趋势：\n");
        for (WeightRecord r : records) {
            sb.append(String.format("  %s: %.1fkg\n", r.getRecordDate(), r.getWeightKg()));
        }

        if (records.size() >= 2) {
            double first = records.get(records.size() - 1).getWeightKg().doubleValue();
            double last = records.get(0).getWeightKg().doubleValue();
            double diff = last - first;
            sb.append(String.format("\n趋势：%.1fkg → %.1fkg（%s%.1fkg）",
                first, last, diff > 0 ? "+" : "", diff));
        }

        return ToolResult.success(sb.toString());
    }
}
