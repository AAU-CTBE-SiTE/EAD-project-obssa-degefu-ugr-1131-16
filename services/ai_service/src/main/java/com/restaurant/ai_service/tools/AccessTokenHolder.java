package com.restaurant.ai_service.tools;

import com.restaurant.ai_service.security.CookieOrHeaderBearerTokenResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@Component
@RequestScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class AccessTokenHolder {

    private final HttpServletRequest request;
    private final CookieOrHeaderBearerTokenResolver bearerTokenResolver;

    public AccessTokenHolder(
            HttpServletRequest request,
            CookieOrHeaderBearerTokenResolver bearerTokenResolver
    ) {
        this.request = request;
        this.bearerTokenResolver = bearerTokenResolver;
    }

    public String bearerHeader() {
        String token = bearerTokenResolver.resolve(request);
        if (token == null || token.isBlank()) {
            return null;
        }
        return "Bearer " + token;
    }
}
