package com.restaurant.ai_service.tools;

import com.restaurant.ai_service.security.CookieOrHeaderBearerTokenResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AiCallContextFilter extends OncePerRequestFilter {

    private final AccessTokenHolder accessTokenHolder;
    private final ToolCallRecorder toolCallRecorder;
    private final CookieOrHeaderBearerTokenResolver bearerTokenResolver;

    public AiCallContextFilter(
            AccessTokenHolder accessTokenHolder,
            ToolCallRecorder toolCallRecorder,
            CookieOrHeaderBearerTokenResolver bearerTokenResolver
    ) {
        this.accessTokenHolder = accessTokenHolder;
        this.toolCallRecorder = toolCallRecorder;
        this.bearerTokenResolver = bearerTokenResolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path == null || !path.startsWith("/api/v1/ai");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String token = bearerTokenResolver.resolve(request);
        if (token != null && !token.isBlank()) {
            accessTokenHolder.useBearer("Bearer " + token);
        }
        toolCallRecorder.start();
        try {
            filterChain.doFilter(request, response);
        } finally {
            toolCallRecorder.stop();
            accessTokenHolder.clearOverride();
        }
    }
}
