package com.restaurant.order_service.client;

import com.restaurant.order_service.exception.ResourceNotFoundException;
import com.restaurant.order_service.exception.ServiceUnavailableException;
import com.restaurant.order_service.exception.UnauthorizedException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PaymentClient {

    private final RestClient paymentRestClient;

    public PaymentClient(RestClient paymentRestClient) {
        this.paymentRestClient = paymentRestClient;
    }

    public PaymentClientResponse getCustomerPaymentByOrder(String accessToken, Long orderId) {
        return getPayment(accessToken, "/api/v1/payments/orders/{orderId}", orderId);
    }

    public PaymentClientResponse getStaffPaymentByOrder(String accessToken, Long orderId) {
        return getPayment(accessToken, "/api/v1/staff/payments/orders/{orderId}", orderId);
    }

    private PaymentClientResponse getPayment(String accessToken, String path, Long orderId) {
        try {
            PaymentClientResponse payment = paymentRestClient.get()
                    .uri(path, orderId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(status -> status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN, (request, response) -> {
                        throw new UnauthorizedException("Payment lookup was rejected");
                    })
                    .onStatus(status -> status == HttpStatus.NOT_FOUND, (request, response) -> {
                        throw new ResourceNotFoundException("Payment for order " + orderId + " was not found");
                    })
                    .body(PaymentClientResponse.class);

            if (payment == null) {
                throw new ResourceNotFoundException("Payment for order " + orderId + " was not found");
            }
            return payment;
        } catch (UnauthorizedException | ResourceNotFoundException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("Payment service is unavailable");
        }
    }
}
