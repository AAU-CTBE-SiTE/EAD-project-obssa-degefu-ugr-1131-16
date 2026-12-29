package com.restaurant.order_service.client;

import com.restaurant.order_service.exception.ResourceNotFoundException;
import com.restaurant.order_service.exception.ServiceUnavailableException;
import com.restaurant.order_service.exception.UnauthorizedException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class CustomerClient {

    private final RestClient customerRestClient;

    public CustomerClient(RestClient customerRestClient) {
        this.customerRestClient = customerRestClient;
    }

    public SavedAddressClientResponse getSavedAddress(String accessToken, Long savedAddressId) {
        try {
            List<SavedAddressClientResponse> addresses = customerRestClient.get()
                    .uri("/api/v1/customers/me/addresses")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(status -> status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN, (request, response) -> {
                        throw new UnauthorizedException("Customer address lookup was rejected");
                    })
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new ResourceNotFoundException("Saved address " + savedAddressId + " was not found");
                    })
                    .body(new ParameterizedTypeReference<>() {
                    });

            if (addresses == null) {
                throw new ResourceNotFoundException("Saved address " + savedAddressId + " was not found");
            }

            return addresses.stream()
                    .filter(address -> savedAddressId.equals(address.id()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Saved address " + savedAddressId + " was not found"));
        } catch (UnauthorizedException | ResourceNotFoundException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("Customer service is unavailable");
        }
    }
}
