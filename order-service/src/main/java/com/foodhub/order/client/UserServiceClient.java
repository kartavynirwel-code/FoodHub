package com.foodhub.order.client;

import com.foodhub.order.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@Slf4j
public class UserServiceClient {

    private final WebClient webClient;

    public UserServiceClient(WebClient.Builder builder,
                             @Value("${services.user-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * GET /users/{id}
     * Forwards the user's JWT so User Service can validate it.
     * Returns null if user not found.
     */
    public UserDTO getUser(Long userId, String bearerToken) {
        log.info("Calling User Service: GET /users/{}", userId);
        try {
            return webClient.get()
                    .uri("/users/{id}", userId)
                    .header("Authorization", bearerToken)
                    .retrieve()
                    .bodyToMono(UserDTO.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            log.warn("User {} not found in User Service", userId);
            return null;
        } catch (WebClientResponseException.Unauthorized e) {
            log.warn("Unauthorized when calling User Service for userId={}", userId);
            throw new RuntimeException("User authentication failed.");
        } catch (Exception e) {
            log.error("User Service unavailable: {}", e.getMessage());
            throw new RuntimeException("User Service is unavailable. Please try again later.");
        }
    }
}
