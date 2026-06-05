package com.fridgeai.common;

import lombok.Builder;
import lombok.Data;

/**
 * Agent 执行上下文
 * 修复架构评审 P0：统一 userId 为 Long，通过上下文传递给工具
 */
@Data
@Builder
public class AgentContext {

    private Long userId;
    private String sessionId;
}
