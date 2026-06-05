package com.fridgeai.agent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fridgeai.agent.model.ClaudeResponse;
import com.fridgeai.agent.model.ContentBlock;
import com.fridgeai.agent.model.Message;
import com.fridgeai.agent.model.StopReason;
import com.fridgeai.agent.model.ToolDefinition;
import com.fridgeai.common.JsonUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * LLM API 客户端 — 支持 OpenAI 兼容格式
 * 使用 @Retryable 实现指数退避重试
 */
@Service
@Slf4j
public class ClaudeClient {

    @Value("${llm.api.key}")
    private String apiKey;

    @Value("${llm.api.url}")
    private String apiUrl;

    @Value("${llm.api.model}")
    private String model;

    @Value("${llm.api.max-tokens}")
    private int maxTokens;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build();

    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json");

    /**
     * 带 Spring Retry 的 LLM 调用
     * 429/5xx 自动重试 3 次，指数退避（1s, 2s, 4s）
     */
    @org.springframework.retry.annotation.Retryable(
        retryFor = {ClaudeApiException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public ClaudeResponse chat(String system, List<Message> messages,
                                List<ToolDefinition> tools) {
        return doChat(system, messages, tools);
    }

    /**
     * 重试耗尽后的降级处理
     */
    @Recover
    public ClaudeResponse chatFallback(ClaudeApiException e, String system,
                                        List<Message> messages, List<ToolDefinition> tools) {
        log.error("LLM API failed after retries: {}", e.getMessage());
        throw new ClaudeApiException("AI 服务暂时不可用，请稍后重试", e.getStatusCode());
    }

    private ClaudeResponse doChat(String system, List<Message> messages,
                                List<ToolDefinition> tools) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("max_tokens", maxTokens);

        List<Map<String, Object>> msgList = new ArrayList<>();
        msgList.add(Map.of("role", "system", "content", system));
        for (Message msg : messages) {
            msgList.add(msg.toOpenAiFormat());
        }
        body.put("messages", msgList);

        if (tools != null && !tools.isEmpty()) {
            body.put("tools", tools.stream()
                .map(ToolDefinition::toOpenAiFormat)
                .collect(Collectors.toList()));
        }

        String jsonBody = JsonUtil.toJson(body);
        log.debug("LLM API request: model={}, messages={}, tools={}",
            model, msgList.size(), tools != null ? tools.size() : 0);

        Request request = new Request.Builder()
            .url(apiUrl + "/chat/completions")
            .addHeader("Authorization", "Bearer " + apiKey)
            .addHeader("Content-Type", "application/json")
            .post(RequestBody.create(jsonBody, JSON_MEDIA_TYPE))
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";

            if (response.code() == 429) {
                log.warn("LLM API rate limited (429)");
                throw new ClaudeApiException("Rate limited", 429);
            }

            if (response.code() >= 500) {
                log.error("LLM API server error: {}", response.code());
                throw new ClaudeApiException("Server error", response.code());
            }

            if (!response.isSuccessful()) {
                log.error("LLM API error: code={}, body={}", response.code(), responseBody);
                throw new ClaudeApiException("API error: " + response.code(), response.code());
            }

            log.debug("LLM API response received, length={}", responseBody.length());
            return parseOpenAiResponse(responseBody);

        } catch (IOException e) {
            log.error("LLM API network error", e);
            throw new ClaudeApiException("Network error: " + e.getMessage(), 0);
        }
    }

    private ClaudeResponse parseOpenAiResponse(String json) {
        OpenAiResponse oaiResp = JsonUtil.fromJson(json, OpenAiResponse.class);
        if (oaiResp == null || oaiResp.getChoices() == null || oaiResp.getChoices().isEmpty()) {
            throw new ClaudeApiException("Empty response from LLM", 0);
        }

        OpenAiChoice choice = oaiResp.getChoices().get(0);
        OpenAiMessage msg = choice.getMessage();

        ClaudeResponse result = new ClaudeResponse();
        result.setId(oaiResp.getId());
        result.setModel(oaiResp.getModel());

        List<ContentBlock> contentBlocks = new ArrayList<>();
        if (msg.getContent() != null && !msg.getContent().isEmpty()) {
            contentBlocks.add(ContentBlock.text(msg.getContent()));
        }
        if (msg.getToolCalls() != null && !msg.getToolCalls().isEmpty()) {
            for (OpenAiToolCall tc : msg.getToolCalls()) {
                Map<String, Object> input = JsonUtil.toMap(tc.getFunction().getArguments());
                contentBlocks.add(ContentBlock.toolUse(tc.getId(), tc.getFunction().getName(), input));
            }
        }

        result.setContent(contentBlocks);
        result.setStopReason("tool_calls".equals(choice.getFinishReason())
            ? StopReason.TOOL_USE : StopReason.END_TURN);

        return result;
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OpenAiResponse {
        private String id;
        private String model;
        private List<OpenAiChoice> choices;
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OpenAiChoice {
        private int index;
        private OpenAiMessage message;
        @JsonProperty("finish_reason") private String finishReason;
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OpenAiMessage {
        private String role;
        private String content;
        @JsonProperty("tool_calls") private List<OpenAiToolCall> toolCalls;
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OpenAiToolCall {
        private String id;
        private String type;
        private OpenAiFunction function;
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OpenAiFunction {
        private String name;
        private String arguments;
    }
}
