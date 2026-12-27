package com.quickbite.catalog;

import com.quickbite.dao.MenuItemRepository;
import com.quickbite.dao.RestaurantRepository;
import com.quickbite.shared.exceptions.NotFoundException;

import java.util.List;


public class MenuCatalog {

    private final RestaurantRepository restaurantRepo;
    private final MenuItemRepository menuItemRepo;

    public MenuCatalog(RestaurantRepository restaurantRepo, MenuItemRepository menuItemRepo) {
        this.restaurantRepo = restaurantRepo;
        this.menuItemRepo = menuItemRepo;
    }

    public Restaurant addRestaurant(Restaurant restaurant) {
        return restaurantRepo.save(restaurant);
    }

    public MenuItem addMenuItem(MenuItem menuItem) {
        return menuItemRepo.save(menuItem);
    }

    public Restaurant findRestaurant(long id) {
        return restaurantRepo.findById(id).orElseThrow(() -> new NotFoundException("Restaurant", id));
    }

    public List<Restaurant> restaurants() {
        return restaurantRepo.findAll();
    }

    public List<MenuItem> menuOf(long restaurantId) {
        return menuItemRepo.findByRestaurantIdOrderById(restaurantId);
    }

    public MenuItem findMenuItem(long id) {
        return menuItemRepo.findById(id).orElseThrow(() -> new NotFoundException("MenuItem", id));
    }

    public boolean reserveMenuItem(long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive: " + quantity);
        }
        return menuItemRepo.reserve(id, quantity) == 1;
    }

    public void releaseMenuItem(long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive: " + quantity);
        }
        if (menuItemRepo.release(id, quantity) != 1) {
            throw new NotFoundException("MenuItem", id);
        }
    }

}
