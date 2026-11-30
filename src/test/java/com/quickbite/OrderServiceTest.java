package com.quickbite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class OrderServiceTest {
    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService();
        service.addRestaurant(new Restaurant(1, "Plov House", "12 Market St", LocalTime.of(0, 0), LocalTime.MAX));
        service.addMenuItem(new MenuItem(101, 1, "Plov", Money.of("8.50", "USD"), true));
        service.addMenuItem(new MenuItem(102, 1, "Green tea", Money.of("2.20", "USD"), true));
        service.addMenuItem(new MenuItem(103, 1, "Samsa", Money.of("1.90", "USD"), false));
    }

    @Test
    void placesOrderWithCorrectTotal() {
        Order order = service.placeOrder(1, Map.of(101L, 2, 102L, 1));
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(2, order.getItems().size());
        assertEquals(Money.of("19.20", "USD"), order.getTotal());
    }

    @Test void rejectsUnavailableItem() {
        assertThrows(RuntimeException.class, () -> service.placeOrder(1, Map.of(103L, 1)));
    }

    @Test void rejectsUnknownRestaurant() {
        assertThrows(RuntimeException.class, () -> service.placeOrder(99, Map.of(101L, 1)));
    }
    @Test
    void rejectsItemFromAnotherRestaurant() {
        service.addRestaurant(new Restaurant(2, "Night Noodles", "3 Station Rd", LocalTime.of(0, 0), LocalTime.MAX));
        service.addMenuItem(new MenuItem(201, 2, "Ramen", Money.of("11.90", "USD"), true));
        assertThrows(RuntimeException.class, () -> service.placeOrder(1, Map.of(201L, 1)));
    }

    @Test
    void threeTeasAtTenCentsAreThirtyCents() {
        service = new OrderService();
        service.addRestaurant(new Restaurant(1, "Plov House", "address", LocalTime.of(8, 0), LocalTime.of(23, 0)));
        service.addMenuItem(new MenuItem(301, 1, "Sugar Cube", Money.of("0.1", "USD"), true));
        Order order = service.placeOrder(1, Map.of(301L, 3));
        assertEquals(order.getTotal(), Money.of("0.3", "USD"));
    }

}
