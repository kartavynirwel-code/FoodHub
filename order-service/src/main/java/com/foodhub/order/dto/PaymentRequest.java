package com.foodhub.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PaymentRequest {
    @JsonProperty("order_reference")
    private String orderReference;
    private BigDecimal amount;

    @JsonProperty("order_reference")
    public String getOrderReference() {
        return orderReference;
    }

    @JsonProperty("order_reference")
    public void setOrderReference(String orderReference) {
        this.orderReference = orderReference;
    }
}
