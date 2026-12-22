package com.quickbite.ordering;

import com.quickbite.shared.Money;
import com.quickbite.catalog.MenuItem;

import java.util.Objects;

public record OrderItem(long menuItemId, String name, Money unitPrice, int quantity) {
    public OrderItem {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(unitPrice, "unitPrice");
        if(quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive: " + quantity);
        }
    }

    public static OrderItem of(MenuItem item, int quantity) {
        return new OrderItem(item.getId(), item.getName(), item.getPrice(), quantity);
    }
    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
