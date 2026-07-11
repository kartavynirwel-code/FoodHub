package com.foodhub.order.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentResponse {
    private Long id;
    private String orderReference;
    private BigDecimal amount;
    private String status;            // SUCCESS | FAILED
    private String failureReason;
    private LocalDateTime processedAt;
}
