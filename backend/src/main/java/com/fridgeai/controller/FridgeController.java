package com.fridgeai.controller;

import com.fridgeai.agent.ClaudeClient;
import com.fridgeai.agent.model.ClaudeResponse;
import com.fridgeai.agent.model.Message;
import com.fridgeai.common.ApiResult;
import com.fridgeai.common.JsonUtil;
import com.fridgeai.entity.FridgeItem;
import com.fridgeai.service.FridgeService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fridge")
@Slf4j
public class FridgeController {

    @Autowired
    private FridgeService fridgeService;

    @Autowired
    private ClaudeClient claudeClient;

    /**
     * 查看食材库存
     */
    @GetMapping("/list")
    public ApiResult<List<FridgeItem>> list(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "all") String category) {
        List<FridgeItem> items = fridgeService.queryActiveItems(userId, category);
        return ApiResult.success(items);
    }

    /**
     * 小票识别（只识别，不入库）
     */
    @PostMapping("/scan-receipt")
    public ApiResult<?> scanReceipt(
            @RequestParam("image") MultipartFile file,
            @RequestParam Long userId) {
        try {
            String base64 = Base64.getEncoder().encodeToString(file.getBytes());

            String prompt = """
                请识别这张购物小票中的商品信息。
                以 JSON 数组格式返回，每个商品包含：
                - name: 商品名称
                - quantity: 数量
                - unit: 单位（个/斤/克/盒/袋）
                - category: 分类（蔬菜/水果/肉类/蛋奶/粮油/调味品/其他）
                只返回 JSON 数组。
                """;

            List<Message> messages = List.of(
                Message.user(List.of(
                    com.fridgeai.agent.model.ContentBlock.text(prompt)
                    // 注意：图片需要特殊处理，MVP 阶段先用文本
                ))
            );

            // MVP 阶段：提示用户手动输入
            return ApiResult.success(Map.of(
                "status", "manual_input_required",
                "message", "图片识别功能开发中，请使用自然语言输入食材"
            ));

        } catch (Exception e) {
            log.error("Scan receipt failed", e);
            return ApiResult.error("小票识别失败: " + e.getMessage());
        }
    }

    /**
     * 确认入库（前端确认后直接调用，不经过 Agent）
     */
    @PostMapping("/confirm-purchase")
    public ApiResult<?> confirmPurchase(@RequestBody ConfirmPurchaseRequest request) {
        Long purchaseId = fridgeService.batchAddItems(
            request.getUserId(), request.getItems(), request.getSource());
        return ApiResult.success(Map.of(
            "purchaseId", purchaseId,
            "itemCount", request.getItems().size()
        ));
    }

    @Data
    public static class ConfirmPurchaseRequest {
        private Long userId;
        private List<Map<String, Object>> items;
        private String source = "receipt";
    }
}
