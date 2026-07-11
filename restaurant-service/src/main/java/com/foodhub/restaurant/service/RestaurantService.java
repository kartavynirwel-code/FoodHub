package com.foodhub.restaurant.service;

import com.foodhub.restaurant.exception.ResourceNotFoundException;
import com.foodhub.restaurant.model.Restaurant;
import com.foodhub.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public List<Restaurant> getAllActiveRestaurants() {
        log.info("Fetching all active restaurants");
        return restaurantRepository.findByActiveTrue();
    }

    public Restaurant getRestaurantById(Long id) {
        log.info("Fetching restaurant with id={}", id);
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    @Transactional
    public Restaurant createRestaurant(Restaurant restaurant) {
        log.info("Creating restaurant: {}", restaurant.getName());
        return restaurantRepository.save(restaurant);
    }

    @Transactional
    public Restaurant updateRestaurant(Long id, Restaurant updated) {
        Restaurant existing = getRestaurantById(id);
        existing.setName(updated.getName());
        existing.setAddress(updated.getAddress());
        existing.setPhone(updated.getPhone());
        existing.setCuisineType(updated.getCuisineType());
        existing.setActive(updated.getActive());
        return restaurantRepository.save(existing);
    }
}
