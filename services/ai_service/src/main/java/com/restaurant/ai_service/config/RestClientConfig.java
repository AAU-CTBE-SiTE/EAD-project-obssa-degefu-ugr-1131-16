package com.restaurant.ai_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    RestClient restaurantRestClient(
            RestClient.Builder builder,
            @Value("${services.restaurant.base-url}") String baseUrl
    ) {
        return buildClient(builder, baseUrl);
    }

    @Bean
    RestClient orderRestClient(
            RestClient.Builder builder,
            @Value("${services.order.base-url}") String baseUrl
    ) {
        return buildClient(builder, baseUrl);
    }

    private RestClient buildClient(RestClient.Builder builder, String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
