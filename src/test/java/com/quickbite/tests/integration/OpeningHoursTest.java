package com.quickbite.tests.integration;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.OpeningHours;
import com.quickbite.catalog.Restaurant;
import com.quickbite.customer.CustomerService;
import com.quickbite.dao.OrderRepository;
import com.quickbite.ordering.OrderService;
import com.quickbite.shared.exceptions.RestaurantClosedException;
import com.quickbite.tests.shared.TestFixtures;
import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@QuickBiteIntegrationTest
@Transactional
public class OpeningHoursTest {
    @Autowired
    MenuCatalog catalog;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    CustomerService customers;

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

        assertDoesNotThrow(() -> atNoon.placeOrder(TestFixtures.order(2, Map.of(201L, 1))));
        assertThrows(RestaurantClosedException.class, () -> atNight.placeOrder(TestFixtures.order(2, Map.of(201L, 1))));
    }

    private OrderService serviceAt(String instant) {
        OrderService service = new OrderService(catalog, orderRepository, customers, TestFixtures.fixedClock(instant), TestFixtures.limits());
        Restaurant restaurant = catalog.findRestaurant(2L);
        restaurant.setOpeningHours(LocalTime.of(9, 0), LocalTime.of(18, 0));
        catalog.addRestaurant(restaurant);
        return service;
    }
}
