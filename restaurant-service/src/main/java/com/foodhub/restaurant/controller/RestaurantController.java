package com.foodhub.restaurant.controller;

import com.foodhub.restaurant.model.Restaurant;
import com.foodhub.restaurant.model.MenuItem;
import com.foodhub.restaurant.service.MenuItemService;
import com.foodhub.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final MenuItemService menuItemService;

    /** GET /restaurants — list all active restaurants */
    @GetMapping
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllActiveRestaurants());
    }

    /** GET /restaurants/{id} — get restaurant by ID */
    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getRestaurant(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    /** POST /restaurants — create a new restaurant */
    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@Valid @RequestBody Restaurant restaurant) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restaurantService.createRestaurant(restaurant));
    }

    /** PUT /restaurants/{id} — update restaurant details */
    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody Restaurant restaurant) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, restaurant));
    }

    /** GET /restaurants/{id}/menu — get menu for a restaurant */
    @GetMapping("/{id}/menu")
    public ResponseEntity<List<MenuItem>> getMenu(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.getMenuByRestaurant(id));
    }

    /** POST /restaurants/{id}/menu-items — add a menu item */
    @PostMapping("/{id}/menu-items")
    public ResponseEntity<MenuItem> addMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItem menuItem) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(menuItemService.createMenuItem(id, menuItem));
    }
}
