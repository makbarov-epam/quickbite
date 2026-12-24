package com.quickbite.tests.catalog;

import com.quickbite.catalog.MenuItem;
import com.quickbite.shared.Money;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MenuItemEqualityTest {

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
