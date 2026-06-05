package com.fridgeai.common;

import com.fridgeai.agent.ClaudeApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ClaudeApiException.class)
    public ApiResult<?> handleClaudeApiException(ClaudeApiException e) {
        log.error("Claude API error: {}", e.getMessage());
        if (e.getStatusCode() == 429) {
            return ApiResult.error(429, "AI 服务繁忙，请稍后重试");
        }
        return ApiResult.error(502, "AI 服务异常: " + e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ApiResult<?> handleRuntimeException(RuntimeException e) {
        log.error("Runtime exception", e);
        return ApiResult.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ApiResult<?> handleException(Exception e) {
        log.error("Unexpected exception", e);
        return ApiResult.error("服务器内部错误");
    }
}
