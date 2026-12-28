package com.quickbite.ordering;

import com.quickbite.shared.Address;
import com.quickbite.shared.Money;
import com.quickbite.shared.exceptions.IllegalOrderTransitionException;
import com.quickbite.shared.Identifiable;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "orders")
public class Order implements Identifiable<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "orders_seq")
    @SequenceGenerator(name = "orders_seq",
            sequenceName = "orders_id_seq",
            allocationSize = 50)
    private Long id;

    @Column(name = "restaurant_id", nullable = false)
    private long restaurantId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_item",
            joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_no")
    private List<OrderItem> items;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private OrderStatus status = OrderStatus.PLACED;

    @Column(name = "placed_at", nullable = false)
    private Instant placedAt;

    @Column(name = "customer_id")
    private Long customerId;

    @Embedded
    @AttributeOverride(name = "street", column = @Column(name = "delivery_street"))
    @AttributeOverride(name = "city", column = @Column(name = "delivery_city"))
    @AttributeOverride(name = "postalCode", column = @Column(name = "delivery_postal_code"))
    @AttributeOverride(name = "instructions", column = @Column(name = "delivery_instructions"))
    private Address deliveryAddress;


    protected Order() {
        items = new ArrayList<>();
    }

    public Order(long restaurantId, Long customerId, Address deliveryAddress, List<OrderItem> items, Instant placedAt) {
        this(null, restaurantId, customerId, deliveryAddress, items, placedAt);
    }

    public Order(Long id, long restaurantId, Long customerId, Address deliveryAddress, List<OrderItem> items, Instant placedAt) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        this.id = id;
        this.restaurantId = restaurantId;
        this.customerId = Objects.requireNonNull(customerId, "customerId");
        this.deliveryAddress = Objects.requireNonNull(deliveryAddress, "deliveryAddress");
        this.items = new ArrayList<>(items);
        this.placedAt = Objects.requireNonNull(placedAt, "placedAt");
    }

    public Long getId() {
        return id;
    }

    public long getRestaurantId() {
        return restaurantId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        transitionTo(status);
    }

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

    public void accept() {
        transitionTo(OrderStatus.ACCEPTED);
    }

    public void startPreparing() {
        transitionTo(OrderStatus.PREPARING);
    }

    public void pickUp() {
        transitionTo(OrderStatus.PICKED_UP);
    }

    public void deliver() {
        transitionTo(OrderStatus.DELIVERED);
    }

    public void cancel() {
        transitionTo(OrderStatus.CANCELLED);
    }

    private void transitionTo(OrderStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalOrderTransitionException(id, status, next);
        }
        status = next;
    }
}
