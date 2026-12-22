package com.quickbite.dao;

import com.quickbite.catalog.Restaurant;
import com.quickbite.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public final class RestaurantDAO {
    private final InMemoryRepository<Restaurant, Long> restaurants = new InMemoryRepository<>();

    public Restaurant addRestaurant(Restaurant restaurant) {
        return restaurants.save(restaurant);
    }

    public Restaurant find(long restaurantId) {
        return restaurants.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant", restaurantId));
    }

    public List<Restaurant> findAll(){
        return restaurants.findAll();
    }

}
