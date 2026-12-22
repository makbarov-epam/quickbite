package com.quickbite.ordering;

import com.quickbite.shared.Money;
import com.quickbite.shared.exceptions.IllegalOrderTransitionException;
import com.quickbite.shared.Identifiable;

import java.time.Instant;
import java.util.List;

public final class Order implements Identifiable<Long> {
    private final long id;
    private final long restaurantId;
    private final List<OrderItem> items;
    private OrderStatus status = OrderStatus.PLACED;
    private final Instant placedAt;

    public Order(long id, long restaurantId, List<OrderItem> items, Instant instant) {
        if(items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        this.id = id;
        this.restaurantId = restaurantId;
        this.items = List.copyOf(items);
        this.placedAt = instant;
    }

    public Long getId() { return id; }
    public long getRestaurantId() { return restaurantId; }
    public Instant getPlacedAt() { return placedAt; }

    public List<OrderItem> getItems() { return items; }
    public OrderStatus getStatus() { return status; }

    public void setStatus(OrderStatus status) { transitionTo(status); }

    public Money getTotal() {
        return items.stream().map(OrderItem::lineTotal).reduce(Money::plus).orElseThrow();
    }

    @Override
    public String toString() {
        return "Order{id=" + id + ", status=" + status + ", total=" + getTotal() + ", placedAt=" + getPlacedAt() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order order)) return false;

        return id == order.id;
    }
    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    public void accept() { transitionTo(OrderStatus.ACCEPTED); }
    public void startPreparing() { transitionTo(OrderStatus.PREPARING); }
    public void pickUp() { transitionTo(OrderStatus.PICKED_UP); }
    public void deliver() { transitionTo(OrderStatus.DELIVERED); }
    public void cancel() { transitionTo(OrderStatus.CANCELLED); }

    private void transitionTo(OrderStatus next) {
        if(!status.canTransitionTo(next)) {
            throw new IllegalOrderTransitionException(id, status, next);
        }
        status = next;
    }
}
