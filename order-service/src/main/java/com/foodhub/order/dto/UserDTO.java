package com.foodhub.order.dto;

import lombok.Data;

/** Mirrors User from User Service */
@Data
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String deliveryAddress;
}
