package com.quickbite.dao;

import com.quickbite.Restaurant;
import com.quickbite.exceptions.NotFoundException;

public final class RestaurantDAO {
    private final InMemoryRepository<Restaurant, Long> restaurants = new InMemoryRepository<>();

    public Restaurant addRestaurant(Restaurant restaurant) {
        return restaurants.save(restaurant);
    }

    public Restaurant find(long restaurantId) {
        return restaurants.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant", restaurantId));
    }
}
