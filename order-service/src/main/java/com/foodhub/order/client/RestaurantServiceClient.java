package com.foodhub.order.client;

import com.foodhub.order.dto.MenuItemDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@Slf4j
public class RestaurantServiceClient {

    private final WebClient webClient;

    public RestaurantServiceClient(WebClient.Builder builder,
                                   @Value("${services.restaurant-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * GET /menu-items/{id}
     * Returns null if item not found (404).
     * Throws RuntimeException on network/service errors.
     */
    public MenuItemDTO getMenuItem(Long menuItemId) {
        log.info("Calling Restaurant Service: GET /menu-items/{}", menuItemId);
        try {
            return webClient.get()
                    .uri("/menu-items/{id}", menuItemId)
                    .retrieve()
                    .bodyToMono(MenuItemDTO.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Menu item {} not found in Restaurant Service", menuItemId);
            return null;
        } catch (Exception e) {
            log.error("Restaurant Service unavailable: {}", e.getMessage());
            throw new RuntimeException("Restaurant Service is unavailable. Please try again later.");
        }
    }
}
