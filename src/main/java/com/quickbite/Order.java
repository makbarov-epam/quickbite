package com.quickbite;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

public final class Order {
    private final long id;
    private final long restaurantId;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.PLACED;
    private final LocalDateTime placedAt;

    public Order(long id, long restaurantId, LocalDateTime placedAt) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.placedAt = placedAt;
    }

    public long getId() { return id; }
    public long getRestaurantId() { return restaurantId; }
    public LocalDateTime getPlacedAt() { return placedAt; }

    public List<OrderItem> getItems() { return items; }
    public OrderStatus getStatus() { return status; }

    public void setStatus(OrderStatus status) { this.status = status; }

    public Money getTotal() {
        Money total = Money.of("0", "USD");
        for (OrderItem item : items) {
            total = total.plus(item.getLineTotal());
        }
        return total;
    }

    @Override
    public String toString() {
        return "Order{id=" + id + ", status=" + status + ", total=" + getTotal() + "}";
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

}
