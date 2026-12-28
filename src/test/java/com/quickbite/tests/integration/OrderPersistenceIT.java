package com.quickbite.tests.integration;

import com.quickbite.dao.OrderRepository;
import com.quickbite.ordering.Order;
import com.quickbite.tests.shared.TestFixtures;
import com.quickbite.ordering.OrderItem;
import com.quickbite.ordering.OrderService;
import com.quickbite.ordering.OrderStatus;
import com.quickbite.shared.Money;
import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuickBiteIntegrationTest
@Transactional
public class OrderPersistenceIT {
    @Autowired
    OrderService orderService;

    @Autowired
    OrderRepository orders;

    @Autowired
    EntityManager entityManager;

    @Test
    public void orderSurvivesAReload() {
        Map<Long, Integer> cart = new LinkedHashMap<>();
        cart.put(101L, 2);
        cart.put(102L, 1);
        Order placed = orderService.placeOrder(TestFixtures.order(1, cart));

        entityManager.flush();
        entityManager.clear();                      // forget everything: the next read hits the database

        Order reloaded = orders.findById(placed.getId()).orElseThrow();
        assertEquals(Money.of("19.20", "EUR"), reloaded.getTotal());
        assertEquals(List.of(101L, 102L), reloaded.getItems().stream().map(OrderItem::menuItemId).toList());
        assertEquals(OrderStatus.PLACED, reloaded.getStatus());
    }

    @Test
    public void transitionIsSavedWithoutCallingSave() {
        long id = orderService.placeOrder(TestFixtures.order(1, Map.of(102L, 1))).getId();
        orderService.accept(id);
        entityManager.flush();
        entityManager.clear();
        assertEquals(OrderStatus.ACCEPTED, orders.findById(id).orElseThrow().getStatus());
    }

}
