package com.quickbite.tests.catalog;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.OpeningHours;
import com.quickbite.catalog.Restaurant;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.ordering.OrderService;
import com.quickbite.shared.exceptions.RestaurantClosedException;
import com.quickbite.tests.support.TestFixtures;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class OpeningHoursTest {
    @Test
    void restaurantAnswersInItsOwnZone() {
        OpeningHours lunch = new OpeningHours(LocalTime.of(11, 0), LocalTime.of(15, 0));
        Restaurant berlin = new Restaurant(1L, "Plov House", "12 Market St", TestFixtures.BERLIN, lunch);
        assertTrue(berlin.isOpenAt(Instant.parse("2026-11-09T10:30:00Z"))); // 11:30 CET
        assertTrue(berlin.isOpenAt(Instant.parse("2026-07-09T10:30:00Z"))); // 12:30 CEST
        assertFalse(berlin.isOpenAt(Instant.parse("2026-11-09T14:30:00Z"))); // 15:30 CET
    }
    @Test
    void orderPlacementUsesTheInjectedClock() {
        OrderService atNoon = serviceAt("2026-11-09T11:00:00Z");
        OrderService atNight = serviceAt("2026-11-09T22:00:00Z");

        assertDoesNotThrow(() -> atNoon.placeOrder(2, Map.of(201L, 1)));
        assertThrows(RestaurantClosedException.class, () -> atNight.placeOrder(2, Map.of(201L, 1)));
    }

    private static OrderService serviceAt(String instant) {
        MenuCatalog catalog = TestFixtures.catalog();
        OrderService service = new OrderService(catalog, new OrdersDAO(), TestFixtures.fixedClock(instant), TestFixtures.limits());
        OpeningHours hours = new OpeningHours(LocalTime.of(9, 0), LocalTime.of(18, 0));
        service.addRestaurant(new Restaurant(2L, "Day Cafe", "2 Central Sq", TestFixtures.BERLIN, hours));
        service.addMenuItem(new MenuItem(201L, 2L, "Coffee", TestFixtures.eur("3.00"), true));
        return service;
    }
}
