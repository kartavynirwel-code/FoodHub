package com.foodhub.order.controller;

import com.foodhub.order.dto.OrderRequest;
import com.foodhub.order.dto.OrderResponse;
import com.foodhub.order.security.JwtUtil;
import com.foodhub.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final JwtUtil jwtUtil;

    /** POST /orders — place a new order */
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderRequest request,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String bearerToken = httpRequest.getHeader("Authorization");

        log.info("POST /orders from userId={}", userId);
        OrderResponse response = orderService.placeOrder(request, userId, bearerToken);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** GET /orders/{id} — get a specific order (only if it belongs to the caller) */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long requestingUserId = (Long) httpRequest.getAttribute("authenticatedUserId");
        log.info("GET /orders/{} from userId={}", id, requestingUserId);
        return ResponseEntity.ok(orderService.getOrderById(id, requestingUserId));
    }

    /** GET /orders/user/{userId} — get all orders for a user (only your own) */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUser(@PathVariable Long userId, HttpServletRequest httpRequest) {
        Long requestingUserId = (Long) httpRequest.getAttribute("authenticatedUserId");
        log.info("GET /orders/user/{} from userId={}", userId, requestingUserId);
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId, requestingUserId));
    }

    /** Health check */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\":\"UP\",\"service\":\"order-service\"}");
    }
}
