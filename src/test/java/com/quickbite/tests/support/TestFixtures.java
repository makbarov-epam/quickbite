package com.quickbite.tests.support;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.OpeningHours;
import com.quickbite.catalog.Restaurant;
import com.quickbite.dao.MenuItemDAO;
import com.quickbite.dao.RestaurantDAO;
import com.quickbite.ordering.OrderLimits;
import com.quickbite.shared.Money;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public final class TestFixtures {
    public static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    private TestFixtures() {
    }

    public static Money eur(String amount) {
        return Money.of(amount, "EUR");
    }

    public static OrderLimits limits() {
        return new OrderLimits(20, 50);
    }

    public static Clock fixedClock(String isoInstant) {
        return Clock.fixed(Instant.parse(isoInstant), ZoneOffset.UTC);
    }

    /** A small world: Plov House (24h) with plov, tea and sold-out samsa. */
    public static MenuCatalog catalog() {
        MenuCatalog catalog = new MenuCatalog(new RestaurantDAO(), new MenuItemDAO());
        catalog.addRestaurant(new Restaurant(1L, "Plov House", "12 Market St", BERLIN, OpeningHours.ALL_DAY));
        catalog.addMenuItem(new MenuItem(101L, 1, "Plov", eur("8.50"), true));
        catalog.addMenuItem(new MenuItem(102L, 1, "Green tea", eur("2.20"), true));
        catalog.addMenuItem(new MenuItem(103L, 1, "Samsa", eur("1.90"), false));
        return catalog;
    }
}
