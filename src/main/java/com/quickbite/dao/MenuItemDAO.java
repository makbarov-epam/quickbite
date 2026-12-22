package com.quickbite.dao;

import com.quickbite.catalog.MenuItem;
import com.quickbite.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public final class MenuItemDAO {
    private final InMemoryRepository<MenuItem, Long> menuItems = new InMemoryRepository<>();

    public MenuItem addMenuItem(MenuItem menuItem) {
        return menuItems.save(menuItem);
    }

    public MenuItem menuItem(long menuItemId) {
        return menuItems.findById(menuItemId)
                .orElseThrow(() -> new NotFoundException("MenuItem", menuItemId));
    }

    public List<MenuItem> menuItemsForRestaurant(long restaurantId) {
        return menuItems.findAll(item -> item.getRestaurantId() == restaurantId);
    }
}
