package com.quickbite.ordering;

import com.quickbite.shared.Money;
import com.quickbite.shared.exceptions.IllegalOrderTransitionException;
import com.quickbite.shared.Identifiable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order implements Identifiable<Long> {
    @Id
    private long id;

    @Column(name = "restaurant_id", nullable = false)
    private long restaurantId;

    @ElementCollection
    @CollectionTable(name = "order_item", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_no")
    private List<OrderItem> items;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private OrderStatus status = OrderStatus.PLACED;

    @Column(name = "placed_at", nullable = false)
    private Instant placedAt;

    protected Order() {
        items = new ArrayList<>();
    }

    public Order(long id, long restaurantId, List<OrderItem> items, Instant instant) {
        if(items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        this.id = id;
        this.restaurantId = restaurantId;
        this.items = new ArrayList<>(items);
        this.placedAt = instant;
    }

    public Long getId() { return id; }
    public long getRestaurantId() { return restaurantId; }
    public Instant getPlacedAt() { return placedAt; }

    public List<OrderItem> getItems() { return List.copyOf(items); }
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
