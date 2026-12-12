package com.quickbite;

import com.quickbite.model.Identifiable;

public final class MenuItem implements Identifiable<Long> {
    private final long id;
    private final long restaurantId;
    private String name;
    private Money price;
    private boolean available;

    public MenuItem(long id, long restaurantId, String name, Money price, boolean available) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public Long getId() { return id; }
    public long getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Money getPrice() { return price; }
    public void setPrice(Money price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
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
