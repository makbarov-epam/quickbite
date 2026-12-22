package com.quickbite.ordering;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.Restaurant;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.shared.exceptions.InvalidOrderException;
import com.quickbite.shared.exceptions.ItemUnavailableException;
import com.quickbite.shared.exceptions.QuickBiteException;
import com.quickbite.shared.exceptions.RestaurantClosedException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.*;

@Service
public final class OrderService {


    private final MenuCatalog catalog;
    private final OrdersDAO orders;

    private final Clock clock;

    public OrderService(MenuCatalog menuCatalog, OrdersDAO ordersDAO, Clock clock) {
        this.catalog = menuCatalog;
        this.orders = ordersDAO;
        this.clock = clock;
    }

    public void addRestaurant(Restaurant restaurant) {
        catalog.addRestaurant(restaurant);
    }

    public void addMenuItem(MenuItem menuItem) {
        catalog.addMenuItem(menuItem);
    }

    public Restaurant findRestaurant(long restaurantId) {
        return catalog.findRestaurant(restaurantId);
    }
//    public MenuItem findMenuItem(long menuId) {
//        return catalog.menuItem(menuId);
//    }
    public Order findOrder(long orderId) {
        return orders.find(orderId);
    }

    public List<Order> getOrders() {
        return orders.findAll();
    }
    public void removeOrder(Long orderId) {
        orders.remove(orderId);
    }

    public Order placeOrder(long restaurantId, Map<Long, Integer> quantitiesByMenuItemId) {
        Restaurant restaurant = findRestaurant(restaurantId);

        if (!restaurant.isOpenAt(clock.instant())) {
             throw new RestaurantClosedException(restaurant.getName());
        }

        Map<MenuItem, Integer> reserved = new LinkedHashMap<>();
        List<OrderItem> orderItems = new ArrayList<>();
        try {
            for (Map.Entry<Long, Integer> entry : quantitiesByMenuItemId.entrySet()) {
                MenuItem item = catalog.findMenuItem(entry.getKey());
                if (item.getRestaurantId() != restaurantId) {
                    throw new InvalidOrderException("Menu item " + item.getId() + " is not from restaurant " + restaurantId);
                }
                if (!item.isAvailable() || !item.tryReserve(entry.getValue())) {
                    throw new ItemUnavailableException(item.getId(), item.getName());
                }
                reserved.put(item, entry.getValue());

                OrderItem orderItem = OrderItem.of(item, entry.getValue());
                orderItems.add(orderItem);
            }
            return orders.create(restaurantId, orderItems, clock.instant());
        }
        catch (QuickBiteException exception) {
            reserved.forEach(MenuItem::release);
            throw exception;
        }


    }

    public void accept(long orderId) {
        Order order = findOrder(orderId);
        order.accept();
    }

    public void startPreparing(long orderId) {
        Order order = findOrder(orderId);
        order.startPreparing();
    }

    public void pickUp(long orderId) {
        Order order = findOrder(orderId);
        order.pickUp();
    }

    public void deliver(long orderId) {
        Order order = findOrder(orderId);
        order.deliver();
    }

    public void cancel(long orderId) {
        Order order = findOrder(orderId);
        order.cancel();
    }
}
