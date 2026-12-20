package com.quickbite;

import com.quickbite.dao.InMemoryRepository;
import com.quickbite.exceptions.*;

import java.time.Clock;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public final class OrderService {

    private final InMemoryRepository<Restaurant, Long> restaurants = new InMemoryRepository<>();
    private final InMemoryRepository<MenuItem, Long> menuItems = new InMemoryRepository<>();
    private final InMemoryRepository<Order, Long> orders = new InMemoryRepository<>();

    private AtomicLong nextOrderId = new AtomicLong(1);

    private final Clock clock;

    public OrderService(Clock clock) {
        this.clock = clock;
    }

    public void addRestaurant(Restaurant restaurant) {
        restaurants.save(restaurant);
    }

    public void addMenuItem(MenuItem menuItem) {
        menuItems.save(menuItem);
    }

    public Restaurant findRestaurant(long restaurantId) {
        return restaurants.findById(restaurantId).orElseThrow( () -> new NotFoundException("Restaurant", restaurantId));
    }
    public MenuItem findMenuItem(long menuId) {
        return menuItems.findById(menuId).orElseThrow( () -> new NotFoundException("MenuItem", menuId));
    }
    public Order findOrder(long orderId) {
        return orders.findById(orderId).orElseThrow( () -> new NotFoundException("Order", orderId));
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
                MenuItem item = findMenuItem(entry.getKey());
                if (item == null) {
                    throw new NotFoundException("MenuItem", entry.getKey());
                }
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
            return orders.save(
                    new Order(nextOrderId.getAndIncrement(),
                            restaurantId,
                            orderItems,
                            clock.instant())
            );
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
