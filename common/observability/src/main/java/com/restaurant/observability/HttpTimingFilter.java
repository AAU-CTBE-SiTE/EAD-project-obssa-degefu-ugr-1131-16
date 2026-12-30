package com.restaurant.observability;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class HttpTimingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(HttpTimingFilter.class);

    private final Tracer tracer;

    public HttpTimingFilter(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long startNs = System.nanoTime();
        String traceId = currentTraceId();
        if (!traceId.isBlank()) {
            response.setHeader("X-Trace-Id", traceId);
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
            if (traceId.isBlank()) {
                traceId = currentTraceId();
                if (!traceId.isBlank() && !response.isCommitted()) {
                    response.setHeader("X-Trace-Id", traceId);
                }
            }
            log.info("{} {} -> {} in {} ms traceId={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    elapsedMs,
                    traceId);
        }
    }

    private String currentTraceId() {
        Span span = tracer.currentSpan();
        if (span == null || span.context() == null) {
            return "";
        }
        return span.context().traceId();
    }
}
