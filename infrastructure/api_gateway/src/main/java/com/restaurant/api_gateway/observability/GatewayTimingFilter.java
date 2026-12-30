package com.restaurant.api_gateway.observability;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class GatewayTimingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(GatewayTimingFilter.class);

    private final Tracer tracer;

    public GatewayTimingFilter(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startNs = System.nanoTime();
        ServerHttpRequest request = exchange.getRequest();
        String startedTraceId = currentTraceId();
        if (!startedTraceId.isBlank() && !exchange.getResponse().isCommitted()) {
            exchange.getResponse().getHeaders().set("X-Trace-Id", startedTraceId);
        }
        return chain.filter(exchange).doFinally(signal -> {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
            String traceId = currentTraceId();
            if (traceId.isBlank()) {
                traceId = startedTraceId;
            }
            if (traceId.isBlank()) {
                String header = exchange.getResponse().getHeaders().getFirst("X-Trace-Id");
                traceId = header == null ? "" : header;
            }
            if (!traceId.isBlank() && !exchange.getResponse().isCommitted()) {
                exchange.getResponse().getHeaders().set("X-Trace-Id", traceId);
            }
            int status = exchange.getResponse().getStatusCode() == null
                    ? 0
                    : exchange.getResponse().getStatusCode().value();
            log.info("{} {} -> {} in {} ms traceId={}",
                    request.getMethod(),
                    request.getURI().getPath(),
                    status,
                    elapsedMs,
                    traceId);
        });
    }

    private String currentTraceId() {
        Span span = tracer.currentSpan();
        if (span == null || span.context() == null) {
            return "";
        }
        return span.context().traceId();
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
