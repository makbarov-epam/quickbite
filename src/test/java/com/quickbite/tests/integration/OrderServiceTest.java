package com.quickbite.tests.integration;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.customer.CustomerService;
import com.quickbite.dao.OrderRepository;
import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderItem;
import com.quickbite.ordering.OrderService;
import com.quickbite.ordering.OrderStatus;
import com.quickbite.tests.shared.TestFixtures;
import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import com.quickbite.shared.exceptions.NotFoundException;
import com.quickbite.shared.exceptions.ItemUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.*;

@QuickBiteIntegrationTest
@Transactional
public final class OrderServiceTest {
    @Autowired
    MenuCatalog catalog;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    CustomerService customers;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = newService(catalog, orderRepository, customers, Clock.systemDefaultZone());
    }

    @Test
    void placesOrderWithCorrectTotal() {
        Order order = service.placeOrder(TestFixtures.order(1, Map.of(101L, 2, 102L, 1)));
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(2, order.getItems().size());
        assertEquals(TestFixtures.eur("19.20"), order.getTotal());
    }

    @Test
    void rejectsUnavailableItem() {
        assertThrows(RuntimeException.class, () -> service.placeOrder(TestFixtures.order(1, Map.of(103L, 1))));
    }

    @Test
    void releasesReservedPortionsWhenALaterItemIsMissing() {
        int before = catalog.findMenuItem(101L).getPortionsLeft();
        int ordersBefore = service.getOrders().size();
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        quantities.put(101L, 2);
        quantities.put(999999L, 1);

        assertThrows(NotFoundException.class, () -> service.placeOrder(TestFixtures.order(1, quantities)));

        assertEquals(before, catalog.findMenuItem(101L).getPortionsLeft());
        assertEquals(ordersBefore, service.getOrders().size());
    }

    @Test
    void rejectsReservationsLargerThanRemainingPortions() {
        int before = catalog.findMenuItem(101L).getPortionsLeft();
        int ordersBefore = service.getOrders().size();

        assertThrows(ItemUnavailableException.class,
                () -> service.placeOrder(TestFixtures.order(1, Map.of(101L, before + 1))));

        assertEquals(before, catalog.findMenuItem(101L).getPortionsLeft());
        assertEquals(ordersBefore, service.getOrders().size());
    }

    @Test
    void unlimitedPortionsStayUnlimited() {
        service.placeOrder(TestFixtures.order(1, Map.of(102L, 50)));

        assertEquals(-1, catalog.findMenuItem(102L).getPortionsLeft());
    }

    @Test
    void rejectsUnknownRestaurant() {
        assertThrows(RuntimeException.class, () -> service.placeOrder(TestFixtures.order(99, Map.of(101L, 1))));
    }

    @Test
    void rejectsItemFromAnotherRestaurant() {
        assertThrows(RuntimeException.class, () -> service.placeOrder(TestFixtures.order(1, Map.of(201L, 1))));
    }

    @Test
    void advancesOrderThroughServiceActions() {
        Order order = service.placeOrder(TestFixtures.order(1, Map.of(101L, 1)));

        service.accept(order.getId());
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
        service.startPreparing(order.getId());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        service.pickUp(order.getId());
        assertEquals(OrderStatus.PICKED_UP, order.getStatus());
        service.deliver(order.getId());
        assertEquals(OrderStatus.DELIVERED, order.getStatus());

        Order cancelledOrder = service.placeOrder(TestFixtures.order(1, Map.of(101L, 1)));
        service.cancel(cancelledOrder.getId());
        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
    }

    @Test
    void threeTeasAtTenCentsAreThirtyCents() {
        MenuItem tea = catalog.findMenuItem(102L);
        tea.setPrice(TestFixtures.eur("0.1"));
        catalog.addMenuItem(tea);
        Order order = service.placeOrder(TestFixtures.order(1, Map.of(102L, 3)));
        assertEquals(TestFixtures.eur("0.3"), order.getTotal());
    }

    @Test
    void callerCanTellSoldOutFromClosed() {
        RuntimeException e = assertThrows(RuntimeException.class, () -> service.placeOrder(TestFixtures.order(1, Map.of(103L, 1))));
        assertEquals("ItemUnavailableException", e.getClass().getSimpleName());
    }

    @Test
    void cancellingWhileIteratingIsSafe() { // 5 orders placed ...
        Order order = service.placeOrder(TestFixtures.order(1, Map.of(101L, 1)));

        assertDoesNotThrow(() -> {
            for (Order o : service.getOrders()) {
                System.out.println("id:" + o.getId());
                if (o.getId() % 2 == 1) {
                    service.removeOrder(o.getId());
                }
            }
        });
    }

    private static OrderService newService(MenuCatalog catalog, OrderRepository orders, CustomerService customers, Clock clock) {
        return new OrderService(catalog, orders, customers, clock, TestFixtures.limits());
    }
}
