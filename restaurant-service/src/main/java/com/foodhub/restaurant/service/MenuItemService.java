package com.foodhub.restaurant.service;

import com.foodhub.restaurant.exception.ResourceNotFoundException;
import com.foodhub.restaurant.model.MenuItem;
import com.foodhub.restaurant.model.Restaurant;
import com.foodhub.restaurant.repository.MenuItemRepository;
import com.foodhub.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public List<MenuItem> getMenuByRestaurant(Long restaurantId) {
        log.info("Fetching menu for restaurantId={}", restaurantId);
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + restaurantId);
        }
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    public MenuItem getMenuItemById(Long id) {
        log.info("Fetching menu item id={}", id);
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
    }

    @Transactional
    public MenuItem createMenuItem(Long restaurantId, MenuItem item) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));
        item.setRestaurant(restaurant);
        log.info("Creating menu item '{}' for restaurantId={}", item.getName(), restaurantId);
        return menuItemRepository.save(item);
    }

    @Transactional
    public MenuItem updateAvailability(Long id, boolean available) {
        MenuItem item = getMenuItemById(id);
        item.setAvailable(available);
        log.info("Updating availability for menuItemId={} to {}", id, available);
        return menuItemRepository.save(item);
    }
}
