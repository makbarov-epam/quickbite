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
        service.addMenuItem(new MenuItem(101, 1, "Plov", 8.50, true));
        service.addMenuItem(new MenuItem(102, 1, "Green tea", 2.20, true));
        service.addMenuItem(new MenuItem(103, 1, "Samsa", 1.90, false));
    }

    @Test
    void placesOrderWithCorrectTotal() {
        Order order = service.placeOrder(1, Map.of(101L, 2, 102L, 1));
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(2, order.getItems().size());
        assertEquals(19.20, order.getTotal(), 0.0001);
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
        service.addMenuItem(new MenuItem(201, 2, "Ramen", 11.90, true));
        assertThrows(RuntimeException.class, () -> service.placeOrder(1, Map.of(201L, 1)));
    }

}
