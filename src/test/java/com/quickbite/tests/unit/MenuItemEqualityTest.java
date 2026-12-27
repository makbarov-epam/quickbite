package com.quickbite.tests.unit;

import com.quickbite.catalog.MenuItem;
import com.quickbite.shared.Money;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class MenuItemEqualityTest {

    @Test
    void newItemInitializesAllFieldsAndUnlimitedPortions() {
        Money price = Money.of("8.50", "USD");
        MenuItem item = new MenuItem(1L, "Plov", price);

        assertNull(item.getId());
        assertEquals(1L, item.getRestaurantId());
        assertEquals("Plov", item.getName());
        assertEquals(price, item.getPrice());
        assertEquals(-1, item.getPortionsLeft());
        assertTrue(item.isAvailable());
    }

    @Test
    void constructorsPreserveAvailabilityAndPortions() {
        Money price = Money.of("8.50", "USD");
        assertFalse(new MenuItem(1L, "Plov", price, false).isAvailable());
        MenuItem item = new MenuItem(101L, 1L, "Plov", price, true, 20);
        assertTrue(item.isAvailable());
        assertEquals(20, item.getPortionsLeft());
        assertFalse(new MenuItem(101L, 1L, "Plov", price, false, 20).isAvailable());
    }

    @Test
    void distinctUnsavedItemsAreNotEqual() {
        MenuItem first = new MenuItem(1L, "Plov", Money.of("8.50", "USD"));
        MenuItem second = new MenuItem(1L, "Plov", Money.of("8.50", "USD"));

        assertEquals(first, first);
        assertNotEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void reimportedMenuItemCountsOnce() {
        MenuItem monday = new MenuItem(101, 1, "Plov", Money.of("8.50", "USD"), 20);
        MenuItem tuesday = new MenuItem(101, 1, "Plov", Money.of("8.50", "USD"), 20);
        Map<MenuItem, Integer> popularity = new HashMap<>();
        popularity.merge(monday, 1, Integer::sum);
        popularity.merge(tuesday, 1, Integer::sum);
        assertEquals(1, popularity.size(), "Plov should appear once");
    }

    @Test
    void favouritesStillContainItemAfterReimport() {
        Set<MenuItem> favourites = new HashSet<>();
        favourites.add(new MenuItem(101, 1, "Plov", Money.of("8.50", "USD"), 20));
        assertTrue(favourites.contains(new MenuItem(101, 1, "PlovV2", Money.of("9.90", "USD"), 20)));
    }

    @Test
    void receiptInCentsIsNotOffByOne() {
        Money total = Money.of("1.15", "USD"); // e.g. a promo-adjusted total
        double cents = Double.parseDouble(total.times(100).amount().toString()); // what a naive receipt printer does
        assertEquals(115, cents);
    }
}
