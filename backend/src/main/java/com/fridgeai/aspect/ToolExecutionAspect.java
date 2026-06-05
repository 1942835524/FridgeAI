package com.fridgeai.aspect;

import com.fridgeai.agent.model.ToolResult;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * 工具执行 AOP 切面 — PreToolUse / PostToolUse Hook
 * 参考 Claude Code s04：日志记录、耗时统计
 */
@Aspect
@Component
@Slf4j
public class ToolExecutionAspect {

    @Before("execution(* com.fridgeai.agent.ToolChain.execute(..))")
    public void beforeTool(JoinPoint jp) {
        String toolName = (String) jp.getArgs()[0];
        log.info("[PreToolUse] tool={}", toolName);
        MDC.put("tool_start", String.valueOf(System.currentTimeMillis()));
    }

    @AfterReturning(
        pointcut = "execution(* com.fridgeai.agent.ToolChain.execute(..))",
        returning = "result"
    )
    public void afterTool(JoinPoint jp, Object result) {
        String toolName = (String) jp.getArgs()[0];
        long start = Long.parseLong(MDC.get("tool_start"));
        long duration = System.currentTimeMillis() - start;
        ToolResult tr = (ToolResult) result;
        log.info("[PostToolUse] tool={}, success={}, duration={}ms",
            toolName, tr.isSuccess(), duration);
        MDC.remove("tool_start");
    }

    @AfterThrowing(
        pointcut = "execution(* com.fridgeai.agent.ToolChain.execute(..))",
        throwing = "ex"
    )
    public void afterToolError(JoinPoint jp, Exception ex) {
        String toolName = (String) jp.getArgs()[0];
        log.error("[PostToolUse] tool={} failed", toolName, ex);
        MDC.remove("tool_start");
    }
}
