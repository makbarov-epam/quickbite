package com.quickbite.ordering;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.Restaurant;
import com.quickbite.customer.CustomerService;
import com.quickbite.dao.OrderRepository;
import com.quickbite.shared.Address;
import com.quickbite.ordering.web.PlaceOrderCommand;
import com.quickbite.shared.exceptions.InvalidOrderException;
import com.quickbite.shared.exceptions.ItemUnavailableException;
import com.quickbite.shared.exceptions.NotFoundException;
import com.quickbite.shared.exceptions.QuickBiteException;
import com.quickbite.shared.exceptions.RestaurantClosedException;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.util.*;

public class OrderService {


    private final MenuCatalog catalog;
    private final OrderRepository orders;
    private final CustomerService customers;

    private final Clock clock;
    private final OrderLimits limits;

    public OrderService(MenuCatalog menuCatalog, OrderRepository orders, CustomerService customers, Clock clock, OrderLimits limits) {
        this.catalog = menuCatalog;
        this.orders = orders;
        this.customers = customers;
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
        return orders.findById(orderId).orElseThrow(() -> new NotFoundException("Order", orderId));
    }

    public List<Order> getOrders() {
        return orders.findAll();
    }

    @Transactional
    public void removeOrder(Long orderId) {
        orders.deleteById(orderId);
    }

    @Transactional
    public Order placeOrder(PlaceOrderCommand orderCommand) {
        Restaurant restaurant = findRestaurant(orderCommand.restaurantId());
        Address deliveryAddress = customers.deliveryAddress(orderCommand.customerId(), orderCommand.deliveryAddressId());

        if (orderCommand.quantitiesByMenuItemId().size() > limits.maxLines()) {
            throw new InvalidOrderException("At most " + limits.maxLines() + " different items per order");
        }

        if (!restaurant.isOpenAt(clock.instant())) {
            throw new RestaurantClosedException(restaurant.getName());
        }

        Map<MenuItem, Integer> reserved = new LinkedHashMap<>();
        List<OrderItem> orderItems = new ArrayList<>();
        try {
            for (Map.Entry<Long, Integer> entry : orderCommand.quantitiesByMenuItemId().entrySet()) {

                int quantity = entry.getValue();

                MenuItem item = catalog.findMenuItem(entry.getKey());
                if (item.getRestaurantId() != orderCommand.restaurantId()) {
                    throw new InvalidOrderException("Menu item " + item.getId() + " is not from restaurant " + orderCommand.restaurantId());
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
            return orders.save(new Order(orderCommand.restaurantId(), orderCommand.customerId(), deliveryAddress, orderItems, clock.instant()));
        } catch (QuickBiteException exception) {
            reserved.forEach((item, quantity) -> catalog.releaseMenuItem(item.getId(), quantity));
            throw exception;
        }


    }

    @Transactional
    public void accept(long orderId) {
        Order order = findOrder(orderId);
        order.accept();
    }

    @Transactional
    public void startPreparing(long orderId) {
        Order order = findOrder(orderId);
        order.startPreparing();
    }

    @Transactional
    public void pickUp(long orderId) {
        Order order = findOrder(orderId);
        order.pickUp();
    }

    @Transactional
    public void deliver(long orderId) {
        Order order = findOrder(orderId);
        order.deliver();
    }

    @Transactional
    public void cancel(long orderId) {
        Order order = findOrder(orderId);
        order.cancel();
    }
}
