package com.foodhub.order.service;

import com.foodhub.order.client.PaymentServiceClient;
import com.foodhub.order.client.RestaurantServiceClient;
import com.foodhub.order.client.UserServiceClient;
import com.foodhub.order.dto.*;
import com.foodhub.order.model.Order;
import com.foodhub.order.model.OrderItem;
import com.foodhub.order.model.OrderStatus;
import com.foodhub.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantServiceClient restaurantClient;
    private final UserServiceClient userClient;
    private final PaymentServiceClient paymentClient;

    /**
     * Full orchestration flow:
     * 1. Validate user via User Service
     * 2. Validate each menu item via Restaurant Service (price + availability)
     * 3. Persist order as PENDING
     * 4. Call Payment Service
     * 5. Update order to CONFIRMED or FAILED
     */
    @Transactional
    public OrderResponse placeOrder(OrderRequest request, Long userId, String bearerToken) {
        log.info("Placing order for userId={} restaurantId={}", userId, request.getRestaurantId());

        // ── Step 1: Validate user ─────────────────────────────
        UserDTO user = userClient.getUser(userId, bearerToken);
        if (user == null) {
            throw new IllegalArgumentException("User with id " + userId + " not found.");
        }
        log.info("User validated: {}", user.getEmail());

        // ── Step 2: Validate menu items ───────────────────────
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            MenuItemDTO menuItem = restaurantClient.getMenuItem(itemReq.getMenuItemId());

            if (menuItem == null) {
                throw new IllegalArgumentException(
                    "Menu item with id " + itemReq.getMenuItemId() + " not found.");
            }
            if (!Boolean.TRUE.equals(menuItem.getAvailable())) {
                throw new IllegalArgumentException(
                    "Menu item '" + menuItem.getName() + "' is currently unavailable.");
            }
            if (!menuItem.getRestaurantId().equals(request.getRestaurantId())) {
                throw new IllegalArgumentException(
                    "Menu item '" + menuItem.getName() + "' does not belong to restaurant "
                    + request.getRestaurantId() + ".");
            }

            BigDecimal subtotal = menuItem.getPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            orderItems.add(OrderItem.builder()
                    .menuItemId(itemReq.getMenuItemId())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(menuItem.getPrice())
                    .subtotal(subtotal)
                    .build());
        }
        log.info("All {} items validated. Total amount: {}", orderItems.size(), totalAmount);

        // ── Step 3: Save order as PENDING ─────────────────────
        Order order = Order.builder()
                .userId(userId)
                .restaurantId(request.getRestaurantId())
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING)
                .build();

        // Link items to order
        Order savedOrder = orderRepository.save(order);
        orderItems.forEach(item -> item.setOrder(savedOrder));
        savedOrder.setItems(orderItems);
        orderRepository.save(savedOrder);
        log.info("Order persisted with id={} status=PENDING", savedOrder.getId());

        // ── Step 4: Process payment ───────────────────────────
        String orderRef = "ORDER-" + savedOrder.getId();
        PaymentRequest paymentRequest = new PaymentRequest(orderRef, totalAmount);
        PaymentResponse paymentResponse;

        try {
            paymentResponse = paymentClient.processPayment(paymentRequest, bearerToken);
        } catch (RuntimeException e) {
            // Payment service unavailable — mark order as FAILED
            savedOrder.setStatus(OrderStatus.FAILED);
            orderRepository.save(savedOrder);
            log.error("Payment Service error for orderId={}: {}", savedOrder.getId(), e.getMessage());
            throw new RuntimeException("Payment could not be processed: " + e.getMessage());
        }

        // ── Step 5: Update order status based on payment result
        if ("SUCCESS".equalsIgnoreCase(paymentResponse.getStatus())) {
            savedOrder.setStatus(OrderStatus.CONFIRMED);
            log.info("Payment SUCCESS for orderId={}", savedOrder.getId());
        } else {
            savedOrder.setStatus(OrderStatus.FAILED);
            String reason = paymentResponse.getFailureReason();
            log.warn("Payment FAILED for orderId={}: {}", savedOrder.getId(), reason);
            orderRepository.save(savedOrder);
            throw new RuntimeException("Payment failed: " + reason);
        }

        Order finalOrder = orderRepository.save(savedOrder);
        log.info("Order {} finalized with status={}", finalOrder.getId(), finalOrder.getStatus());
        return toResponse(finalOrder);
    }

    public OrderResponse getOrderById(Long orderId, Long requestingUserId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
        if (!order.getUserId().equals(requestingUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not allowed to view this order.");
        }
        return toResponse(order);
    }

    public List<OrderResponse> getOrdersByUserId(Long userId, Long requestingUserId) {
        if (!userId.equals(requestingUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not allowed to view another user's orders.");
        }
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Mapper ─────────────────────────────────────────────
    private OrderResponse toResponse(Order order) {
        OrderResponse resp = new OrderResponse();
        resp.setId(order.getId());
        resp.setUserId(order.getUserId());
        resp.setRestaurantId(order.getRestaurantId());
        resp.setTotalAmount(order.getTotalAmount());
        resp.setStatus(order.getStatus().name());
        resp.setCreatedAt(order.getCreatedAt());
        resp.setUpdatedAt(order.getUpdatedAt());

        if (order.getItems() != null) {
            List<OrderResponse.OrderItemResponse> itemResps = order.getItems().stream().map(item -> {
                OrderResponse.OrderItemResponse ir = new OrderResponse.OrderItemResponse();
                ir.setMenuItemId(item.getMenuItemId());
                ir.setQuantity(item.getQuantity());
                ir.setUnitPrice(item.getUnitPrice());
                ir.setSubtotal(item.getSubtotal());
                return ir;
            }).collect(Collectors.toList());
            resp.setItems(itemResps);
        }
        return resp;
    }
}
