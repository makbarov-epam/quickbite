package com.quickbite;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class OrderService {


    private final List<Restaurant> restaurants = new ArrayList<>();
    private final List<MenuItem> menuItems = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private long nextOrderId = 1;


    public void addRestaurant(Restaurant restaurant) {
        restaurants.add(restaurant);
    }

    public void addMenuItem(MenuItem menuItem) {
        menuItems.add(menuItem);
    }

    public Restaurant findRestaurant(long id) {
        for (Restaurant r : restaurants) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public MenuItem findMenuItem(long id) {
        for (MenuItem m : menuItems) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }
    public Order findOrder(long id) {
        for (Order o : orders) {
            if (o.getId() == id) {
                return o;
            }
        }
        return null;
    }

    public List<Order> getOrders() { return orders; }

    public Order placeOrder(long restaurantId, Map<Long, Integer> quantitiesByMenuItemId) {
        Restaurant restaurant = findRestaurant(restaurantId);
        if (restaurant == null) {
            throw new RuntimeException("Restaurant not found: " + restaurantId);
        }
        if (!restaurant.isOpenAt(LocalTime.now())) {
             throw new RuntimeException("Restaurant is closed");
        }
        Order order = new Order(nextOrderId++, restaurantId, LocalDateTime.now());
        for (Map.Entry<Long, Integer> entry : quantitiesByMenuItemId.entrySet()) {
            MenuItem item = findMenuItem(entry.getKey());
            if(item == null) {
                throw new RuntimeException("Menu item not found: " + entry.getKey());
            }
            if(item.getRestaurantId() != restaurantId) {
                throw new RuntimeException("Menu item " + item.getId() + " is not from restaurant " + restaurantId);
            }
            if(!item.isAvailable()) {
                throw new RuntimeException("Menu item not available: " + item.getName());
            }
            order.getItems().add(new OrderItem(item, entry.getValue()));
        }
        orders.add(order);
        return order;
    }

    public void updateStatus(long orderId, OrderStatus newStatus) { findOrder(orderId).setStatus(newStatus); }
}
