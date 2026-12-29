package com.restaurant.payment_service.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AccessTokenResolver {

    private final CookieOrHeaderBearerTokenResolver bearerTokenResolver;

    public AccessTokenResolver(CookieOrHeaderBearerTokenResolver bearerTokenResolver) {
        this.bearerTokenResolver = bearerTokenResolver;
    }

    public String currentToken() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("No current HTTP request");
        }
        HttpServletRequest request = attributes.getRequest();
        return bearerTokenResolver.resolve(request);
    }
}
