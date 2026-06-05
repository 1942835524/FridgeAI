package com.fridgeai.controller;

import com.fridgeai.agent.AgentService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api")
public class AgentController {

    @Autowired
    private AgentService agentService;

    /**
     * 对话接口（SSE 流式返回）
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestBody ChatRequest request) {
        return agentService.agentLoop(
            request.getSessionId(),
            request.getUserId(),
            request.getMessage()
        );
    }

    @Data
    public static class ChatRequest {
        private String sessionId;
        private Long userId;
        private String message;
    }
}
