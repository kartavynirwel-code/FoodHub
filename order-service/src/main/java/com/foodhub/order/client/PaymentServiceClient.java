package com.foodhub.order.client;

import com.foodhub.order.dto.PaymentRequest;
import com.foodhub.order.dto.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@Slf4j
public class PaymentServiceClient {

    private final WebClient webClient;

    public PaymentServiceClient(WebClient.Builder builder,
                                @Value("${services.payment-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * POST /payments/process
     * Returns PaymentResponse with status SUCCESS or FAILED.
     * Throws RuntimeException on network errors.
     */
    public PaymentResponse processPayment(PaymentRequest request, String bearerToken) {
        log.info("Calling Payment Service: POST /payments/process | ref={} amount={}",
                request.getOrderReference(), request.getAmount());
        try {
            return webClient.post()
                    .uri("/payments/process")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", bearerToken)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(PaymentResponse.class)
                    .block();
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            log.error("Payment Service error response: {}", e.getResponseBodyAsString());
            throw new RuntimeException("Payment Service is unavailable. Please try again later.");
        } catch (Exception e) {
            log.error("Payment Service unavailable: {}", e.getMessage());
            throw new RuntimeException("Payment Service is unavailable. Please try again later.");
        }
    }
}
