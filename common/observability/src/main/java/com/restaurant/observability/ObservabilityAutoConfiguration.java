package com.restaurant.observability;

import io.micrometer.tracing.Tracer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

@AutoConfiguration(afterName = {
        "org.springframework.boot.micrometer.tracing.autoconfigure.MicrometerTracingAutoConfiguration",
        "org.springframework.boot.micrometer.tracing.opentelemetry.autoconfigure.OpenTelemetryTracingAutoConfiguration"
})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ObservabilityAutoConfiguration {

    @Bean
    ExecutionTimingAspect executionTimingAspect() {
        return new ExecutionTimingAspect();
    }

    @Bean
    @ConditionalOnBean(Tracer.class)
    FilterRegistrationBean<HttpTimingFilter> httpTimingFilter(Tracer tracer) {
        FilterRegistrationBean<HttpTimingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new HttpTimingFilter(tracer));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 20);
        return registration;
    }
}
