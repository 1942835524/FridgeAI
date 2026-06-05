package com.fridgeai.common;

/**
 * Agent 上下文持有者（ThreadLocal）
 * 在 AgentService 入口设置，工具执行时通过 get() 获取
 */
public class AgentContextHolder {

    private static final ThreadLocal<AgentContext> CONTEXT = new ThreadLocal<>();

    public static void set(AgentContext context) {
        CONTEXT.set(context);
    }

    public static AgentContext get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
