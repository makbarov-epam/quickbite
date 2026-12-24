package com.quickbite.tests.ordering;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.OpeningHours;
import com.quickbite.catalog.Restaurant;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderService;
import com.quickbite.ordering.OrderStatus;
import com.quickbite.tests.support.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public final class OrderServiceTest {
    private OrderService service;

    @BeforeEach
    void setUp() {
        service = newService(TestFixtures.catalog(), Clock.systemDefaultZone());
    }

    @Test
    void placesOrderWithCorrectTotal() {
        Order order = service.placeOrder(1, Map.of(101L, 2, 102L, 1));
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(2, order.getItems().size());
        assertEquals(TestFixtures.eur("19.20"), order.getTotal());
    }

    @Test void rejectsUnavailableItem() {
        assertThrows(RuntimeException.class, () -> service.placeOrder(1, Map.of(103L, 1)));
    }

    @Test void rejectsUnknownRestaurant() {
        assertThrows(RuntimeException.class, () -> service.placeOrder(99, Map.of(101L, 1)));
    }
    @Test
    void rejectsItemFromAnotherRestaurant() {
        service.addRestaurant(new Restaurant(2, "Night Noodles", "3 Station Rd", TestFixtures.BERLIN, OpeningHours.ALL_DAY));
        service.addMenuItem(new MenuItem(201, 2, "Ramen", TestFixtures.eur("11.90"), true, 20));
        assertThrows(RuntimeException.class, () -> service.placeOrder(1, Map.of(201L, 1)));
    }

    @Test
    void advancesOrderThroughServiceActions() {
        Order order = service.placeOrder(1, Map.of(101L, 1));

        service.accept(order.getId());
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
        service.startPreparing(order.getId());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        service.pickUp(order.getId());
        assertEquals(OrderStatus.PICKED_UP, order.getStatus());
        service.deliver(order.getId());
        assertEquals(OrderStatus.DELIVERED, order.getStatus());

        Order cancelledOrder = service.placeOrder(1, Map.of(101L, 1));
        service.cancel(cancelledOrder.getId());
        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
    }

    @Test
    void threeTeasAtTenCentsAreThirtyCents() {
        service = newService(TestFixtures.catalog(), Clock.systemDefaultZone());
        service.addRestaurant(new Restaurant(1, "Plov House", "address", ZoneId.of("+05:00"), new OpeningHours(LocalTime.of(0, 0), LocalTime.MAX)));
        service.addMenuItem(new MenuItem(301, 1, "Sugar Cube", TestFixtures.eur("0.1"), true, 20));
        Order order = service.placeOrder(1, Map.of(301L, 3));
        assertEquals(TestFixtures.eur("0.3"), order.getTotal());
    }

    @Test
    void callerCanTellSoldOutFromClosed() {
        RuntimeException e = assertThrows(RuntimeException.class, () -> service.placeOrder(1, Map.of(103L, 1)));
        assertEquals("ItemUnavailableException", e.getClass().getSimpleName());
    }
    @Test
    void lookupStaysFastWithManyOrders() {
        for (int i = 0; i < 200_000; i++) {
            service.placeOrder(1, Map.of(101L, 1));
        }
        long start = System.nanoTime();
        for (long id = 1; id <= 10_000; id++) {
            service.findOrder(id * 20);
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        assertTrue(millis < 500, "10k lookups took " + millis + " ms");
    }

    @Test
    void cancellingWhileIteratingIsSafe() { // 5 orders placed ...
        Order order = service.placeOrder(1, Map.of(101L, 1));

        assertDoesNotThrow(() -> {
            for (Order o : service.getOrders()) {
                System.out.println("id:" + o.getId());
                if (o.getId() % 2 == 1) {
                    service.removeOrder(o.getId());
                }
            }
        });
    }

    private static OrderService newService(MenuCatalog catalog, Clock clock) {
        return new OrderService(catalog, new OrdersDAO(), clock, TestFixtures.limits());
    }
}
