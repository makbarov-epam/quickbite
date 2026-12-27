package com.quickbite.ordering;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.Restaurant;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.shared.exceptions.InvalidOrderException;
import com.quickbite.shared.exceptions.ItemUnavailableException;
import com.quickbite.shared.exceptions.QuickBiteException;
import com.quickbite.shared.exceptions.RestaurantClosedException;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.util.*;

public class OrderService {


    private final MenuCatalog catalog;
    private final OrdersDAO orders;

    private final Clock clock;
    private final OrderLimits limits;

    public OrderService(MenuCatalog menuCatalog, OrdersDAO ordersDAO, Clock clock, OrderLimits limits) {
        this.catalog = menuCatalog;
        this.orders = ordersDAO;
        this.clock = clock;
        this.limits = limits;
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

    @Transactional
    public Order placeOrder(long restaurantId, Map<Long, Integer> quantitiesByMenuItemId) {
        Restaurant restaurant = findRestaurant(restaurantId);

        if (quantitiesByMenuItemId.size() > limits.maxLines()) {
            throw new InvalidOrderException("At most " + limits.maxLines() + " different items per order");
        }

        if (!restaurant.isOpenAt(clock.instant())) {
            throw new RestaurantClosedException(restaurant.getName());
        }

        Map<MenuItem, Integer> reserved = new LinkedHashMap<>();
        List<OrderItem> orderItems = new ArrayList<>();
        try {
            for (Map.Entry<Long, Integer> entry : quantitiesByMenuItemId.entrySet()) {

                int quantity = entry.getValue();

                MenuItem item = catalog.findMenuItem(entry.getKey());
                if (item.getRestaurantId() != restaurantId) {
                    throw new InvalidOrderException("Menu item " + item.getId() + " is not from restaurant " + restaurantId);
                }
                if (quantity > limits.maxQuantityPerLine()) {
                    throw new InvalidOrderException("At most " + limits.maxQuantityPerLine() + " of one item per order");
                }

                if (!catalog.reserveMenuItem(item.getId(), quantity)) {
                    throw new ItemUnavailableException(item.getId(), item.getName());
                }
                reserved.put(item, quantity);

                OrderItem orderItem = OrderItem.of(item, quantity);
                orderItems.add(orderItem);
            }
            return orders.create(restaurantId, orderItems, clock.instant());
        } catch (QuickBiteException exception) {
            reserved.forEach((item, quantity) -> catalog.releaseMenuItem(item.getId(), quantity));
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
