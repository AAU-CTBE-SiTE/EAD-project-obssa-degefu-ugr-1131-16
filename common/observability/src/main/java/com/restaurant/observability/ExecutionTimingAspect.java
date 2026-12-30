package com.restaurant.observability;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

@Aspect
public class ExecutionTimingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExecutionTimingAspect.class);

    @Around("(execution(* com.restaurant..controller..*(..)) || execution(* com.restaurant..service..*(..)) || execution(* com.restaurant..tools..*(..))) && !within(jakarta.servlet.Filter+)")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startNs = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
            log.info("{}.{} took {} ms traceId={}",
                    joinPoint.getSignature().getDeclaringType().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    elapsedMs,
                    traceId());
        }
    }

    private static String traceId() {
        String traceId = MDC.get("traceId");
        return traceId == null ? "" : traceId;
    }
}
