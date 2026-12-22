package com.quickbite.catalog;

import com.quickbite.dao.MenuItemDAO;
import com.quickbite.dao.RestaurantDAO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuCatalog {

    private final RestaurantDAO restaurantDAO;
    private final MenuItemDAO menuItemDAO;

    public MenuCatalog(RestaurantDAO restaurantDAO, MenuItemDAO menuItemDAO){
        this.menuItemDAO = menuItemDAO;
        this.restaurantDAO = restaurantDAO;
    }
    public Restaurant addRestaurant(Restaurant restaurant) {
        return restaurantDAO.addRestaurant(restaurant);
    }
    public MenuItem addMenuItem(MenuItem menuItem) {
        return menuItemDAO.addMenuItem(menuItem);
    }
    public Restaurant findRestaurant(long id) {
        return restaurantDAO.find(id);
    }
    public List<Restaurant> restaurants() {
        return restaurantDAO.findAll();
    }
    public List<MenuItem> menuOf(long restaurantId) {
        return menuItemDAO.menuItemsForRestaurant(restaurantId);
    }
    public MenuItem findMenuItem(long id) {
        return menuItemDAO.menuItem(id);
    }

}
