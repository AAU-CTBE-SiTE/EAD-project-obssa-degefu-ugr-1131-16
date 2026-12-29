package com.restaurant.order_service.client;

import com.restaurant.order_service.exception.ResourceNotFoundException;
import com.restaurant.order_service.exception.ServiceUnavailableException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class RestaurantClient {

    private final RestClient restaurantRestClient;

    public RestaurantClient(RestClient restaurantRestClient) {
        this.restaurantRestClient = restaurantRestClient;
    }

    public BranchClientResponse getBranch(Long branchId) {
        try {
            return restaurantRestClient.get()
                    .uri("/api/v1/branches/{branchId}", branchId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new ResourceNotFoundException("Branch " + branchId + " was not found");
                    })
                    .body(BranchClientResponse.class);
        } catch (ResourceNotFoundException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("Restaurant service is unavailable");
        }
    }

    public List<BranchMenuItemClientResponse> getBranchMenu(Long branchId) {
        try {
            return restaurantRestClient.get()
                    .uri("/api/v1/branches/{branchId}/menu", branchId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new ResourceNotFoundException("Branch " + branchId + " was not found");
                    })
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (ResourceNotFoundException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("Restaurant service is unavailable");
        }
    }
}
