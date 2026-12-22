package com.quickbite.catalog;

import com.quickbite.shared.Money;
import com.quickbite.shared.Identifiable;

import java.util.concurrent.atomic.AtomicInteger;


public final class MenuItem implements Identifiable<Long> {
    private final long id;
    private final long restaurantId;
    private String name;
    private Money price;
    private final boolean available;
    private final AtomicInteger portionsLeft;

    private final static int UNLIMITED = -1;

    public MenuItem(long id, long restaurantId, String name, Money price, int portionsLeft) {
        this(id, restaurantId, name, price, true, portionsLeft);
    }

    public MenuItem(long id, long restaurantId, String name, Money price, boolean available) {
        this(id, restaurantId, name, price, available, UNLIMITED);
    }

    public MenuItem(long id, long restaurantId, String name, Money price, boolean available, int portionsLeft) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.available = available;
        this.portionsLeft = new AtomicInteger(portionsLeft);
    }

    public Long getId() { return id; }
    public long getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public int getPortionsLeft() { return portionsLeft.get(); }
    public void setName(String name) { this.name = name; }
    public Money getPrice() { return price; }
    public void setPrice(Money price) { this.price = price; }
    public boolean isAvailable() {
        int current = portionsLeft.get();
        return available && (current == UNLIMITED || current > 0);
    }

    public boolean tryReserve(int quantity) {
        if (quantity <= 0) { throw new IllegalArgumentException("quantity must be positive: " + quantity); }
        while (true) {
            int current = portionsLeft.get();
            if (current == UNLIMITED) { return true; }
            if (current < quantity) { return false; }
            if (portionsLeft.compareAndSet(current, current - quantity)) {
                return true;
            }
        }
    }
    public void release(int quantity) {
        portionsLeft.getAndUpdate(current -> current == UNLIMITED ? current : current + quantity);
    }


    @Override public String toString() { return "MenuItem{id=" + id + ", name='" + name + "', price=" + price + "}"; }

    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuItem menuItem)) return false;

        return id == menuItem.id;
    }
    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
