package com.restaurant.payment_service.client;

import com.restaurant.payment_service.exception.ConflictException;
import com.restaurant.payment_service.exception.ResourceNotFoundException;
import com.restaurant.payment_service.exception.ServiceUnavailableException;
import com.restaurant.payment_service.exception.UnauthorizedException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OrderClient {

    private final RestClient orderRestClient;
    private final String internalSecret;

    public OrderClient(
            RestClient orderRestClient,
            @org.springframework.beans.factory.annotation.Value("${internal.service-secret}") String internalSecret
    ) {
        this.orderRestClient = orderRestClient;
        this.internalSecret = internalSecret;
    }

    public OrderClientResponse getMyOrder(String accessToken, Long orderId) {
        try {
            OrderClientResponse order = orderRestClient.get()
                    .uri("/api/v1/orders/{orderId}", orderId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(status -> status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN, (request, response) -> {
                        throw new UnauthorizedException("Order lookup was rejected");
                    })
                    .onStatus(status -> status == HttpStatus.NOT_FOUND, (request, response) -> {
                        throw new ResourceNotFoundException("Order " + orderId + " was not found");
                    })
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new ResourceNotFoundException("Order " + orderId + " was not found");
                    })
                    .body(OrderClientResponse.class);

            if (order == null) {
                throw new ResourceNotFoundException("Order " + orderId + " was not found");
            }
            return order;
        } catch (UnauthorizedException | ResourceNotFoundException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("Order service is unavailable");
        }
    }

    public void markPaidForCustomer(String accessToken, Long orderId) {
        markPaid(accessToken, "/api/v1/orders/{orderId}/paid", orderId);
    }

    public void markPaidForStaff(String accessToken, Long orderId) {
        markPaid(accessToken, "/api/v1/staff/orders/{orderId}/paid", orderId);
    }

    public void markPaidInternal(Long orderId) {
        try {
            orderRestClient.post()
                    .uri("/api/v1/internal/orders/{orderId}/paid", orderId)
                    .header("X-Internal-Secret", internalSecret)
                    .retrieve()
                    .onStatus(status -> status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN, (request, response) -> {
                        throw new UnauthorizedException("Order payment update was rejected");
                    })
                    .onStatus(status -> status == HttpStatus.NOT_FOUND, (request, response) -> {
                        throw new ResourceNotFoundException("Order " + orderId + " was not found");
                    })
                    .onStatus(status -> status == HttpStatus.CONFLICT, (request, response) -> {
                        throw new ConflictException("Order " + orderId + " could not be marked as paid");
                    })
                    .toBodilessEntity();
        } catch (UnauthorizedException | ResourceNotFoundException | ConflictException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("Order service is unavailable");
        }
    }

    private void markPaid(String accessToken, String path, Long orderId) {
        try {
            orderRestClient.post()
                    .uri(path, orderId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(status -> status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN, (request, response) -> {
                        throw new UnauthorizedException("Order payment update was rejected");
                    })
                    .onStatus(status -> status == HttpStatus.NOT_FOUND, (request, response) -> {
                        throw new ResourceNotFoundException("Order " + orderId + " was not found");
                    })
                    .onStatus(status -> status == HttpStatus.CONFLICT, (request, response) -> {
                        throw new ConflictException("Order " + orderId + " could not be marked as paid");
                    })
                    .toBodilessEntity();
        } catch (UnauthorizedException | ResourceNotFoundException | ConflictException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("Order service is unavailable");
        }
    }
}
