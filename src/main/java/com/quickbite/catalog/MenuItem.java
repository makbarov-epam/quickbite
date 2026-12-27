package com.quickbite.catalog;

import com.quickbite.shared.Money;
import com.quickbite.shared.Identifiable;
import jakarta.persistence.*;

import java.util.concurrent.atomic.AtomicInteger;


@Entity
@Table(name = "menu_item")
public class MenuItem implements Identifiable<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "restaurant_id", nullable = false)
    private long restaurantId;

    @Column(nullable = false)
    private String name;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "price_amount", nullable = false, precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "price_currency", nullable = false, length = 3))
    })
    private Money price;

    @Column(nullable = false)
    private boolean available;

    @Transient
    private final AtomicInteger portionsLeft;

    private final static int UNLIMITED = -1;

    protected MenuItem() {
        portionsLeft = new AtomicInteger(UNLIMITED);
    }

    public MenuItem(long restaurantId, String name, Money price, boolean available) {
        this(restaurantId, name, price, available, UNLIMITED);
    }

    public MenuItem(long restaurantId, String name, Money price, boolean available, int portionsLeft) {
        this();
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.available = available;
        this.portionsLeft.set(portionsLeft);
    }

    public MenuItem(long id, long restaurantId, String name, Money price, int portionsLeft) {
        this(id, restaurantId, name, price, true, portionsLeft);
    }

    public MenuItem(long id, long restaurantId, String name, Money price, boolean available) {
        this(id, restaurantId, name, price, available, UNLIMITED);
    }

    public MenuItem(long id, long restaurantId, String name, Money price, boolean available, int portionsLeft) {
        this(restaurantId, name, price, available, portionsLeft);
        this.id = id;
    }

    public MenuItem(long restaurantId, String name, Money price) {
        this(restaurantId, name, price, true);
    }

    public Long getId() {
        return id;
    }

    public long getRestaurantId() {
        return restaurantId;
    }

    public String getName() {
        return name;
    }

    @Access(AccessType.PROPERTY)
    @Column(name = "portions_left", nullable = false)
    public int getPortionsLeft() {
        return portionsLeft.get();
    }

    private void setPortionsLeft(int portionsLeft) {
        this.portionsLeft.set(portionsLeft);
    }

    public void setName(String name) {
        this.name = name;
    }

    public Money getPrice() {
        return price;
    }

    public void setPrice(Money price) {
        this.price = price;
    }

    public boolean isAvailable() {
        int current = portionsLeft.get();
        return available && (current == UNLIMITED || current > 0);
    }

    public boolean tryReserve(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive: " + quantity);
        }
        while (true) {
            int current = portionsLeft.get();
            if (current == UNLIMITED) {
                return true;
            }
            if (current < quantity) {
                return false;
            }
            if (portionsLeft.compareAndSet(current, current - quantity)) {
                return true;
            }
        }
    }

    public void release(int quantity) {
        portionsLeft.getAndUpdate(current -> current == UNLIMITED ? current : current + quantity);
    }


    @Override
    public String toString() {
        return "MenuItem{id=" + id + ", name='" + name + "', price=" + price + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuItem menuItem)) return false;

        return getId() != null && getId().equals(menuItem.getId());
    }

    @Override
    public int hashCode() {
        return MenuItem.class.hashCode();
    }
}
