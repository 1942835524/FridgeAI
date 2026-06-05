package com.fridgeai.agent;

import lombok.Getter;

@Getter
public class ClaudeApiException extends RuntimeException {

    private final int statusCode;

    public ClaudeApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
}
