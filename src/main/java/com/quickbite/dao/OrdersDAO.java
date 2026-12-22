package com.quickbite.dao;

import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderItem;
import com.quickbite.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public final class OrdersDAO {
    private final InMemoryRepository<Order, Long> orders = new InMemoryRepository<>();
    private final AtomicLong nextOrderId = new AtomicLong(1);

    public Order create(long restaurantId, List<OrderItem> items, Instant placedAt) {
        return orders.save(new Order(nextOrderId.getAndIncrement(), restaurantId, items, placedAt));
    }

    public Order find(long orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order", orderId));
    }

    public List<Order> findAll() {
        return orders.findAll();
    }

    public Order remove(long orderId) {
        return orders.remove(orderId);
    }
}
