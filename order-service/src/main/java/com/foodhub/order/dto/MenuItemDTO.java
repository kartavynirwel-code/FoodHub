package com.foodhub.order.dto;

import lombok.Data;
import java.math.BigDecimal;

/** Mirrors MenuItem from Restaurant Service */
@Data
public class MenuItemDTO {
    private Long id;
    private Long restaurantId;
    private String name;
    private BigDecimal price;
    private Boolean available;
    private String category;
}
