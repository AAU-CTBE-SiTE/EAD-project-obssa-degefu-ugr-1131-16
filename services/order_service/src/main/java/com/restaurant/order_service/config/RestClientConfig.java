package com.restaurant.order_service.config;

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
        return restClient(builder, baseUrl);
    }

    @Bean
    RestClient customerRestClient(
            RestClient.Builder builder,
            @Value("${services.customer.base-url}") String baseUrl
    ) {
        return restClient(builder, baseUrl);
    }

    @Bean
    RestClient paymentRestClient(
            RestClient.Builder builder,
            @Value("${services.payment.base-url}") String baseUrl
    ) {
        return restClient(builder, baseUrl);
    }

    private RestClient restClient(RestClient.Builder builder, String baseUrl) {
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
