package com.foodhub.restaurant.controller;

import com.foodhub.restaurant.model.MenuItem;
import com.foodhub.restaurant.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    /**
     * GET /menu-items/{id}
     * Used by Order Service to fetch price and availability before placing an order.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MenuItem> getMenuItem(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.getMenuItemById(id));
    }

    /**
     * PUT /menu-items/{id}/availability
     * Body: { "available": true | false }
     */
    @PutMapping("/{id}/availability")
    public ResponseEntity<MenuItem> updateAvailability(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        Boolean available = body.get("available");
        if (available == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(menuItemService.updateAvailability(id, available));
    }
}
