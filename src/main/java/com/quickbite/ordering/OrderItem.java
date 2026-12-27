package com.quickbite.ordering;

import com.quickbite.shared.Money;
import com.quickbite.catalog.MenuItem;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

import java.util.Objects;

@Embeddable
public record OrderItem(
        @Column(name = "menu_item_id", nullable = false)
        long menuItemId,
        @Column(nullable = false)
        String name,
        @Embedded
        @AttributeOverrides({
                @AttributeOverride(name = "amount", column = @Column(name = "unit_price_amount", nullable = false, precision = 19, scale = 4)),
                @AttributeOverride(name = "currency", column = @Column(name = "unit_price_currency", nullable = false, length = 3))
        })
        Money unitPrice,
        @Column(nullable = false) int quantity
) {
    public OrderItem {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(unitPrice, "unitPrice");
        if (quantity <= 0) {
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
