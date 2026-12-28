package com.quickbite.tests.integration;

import com.quickbite.catalog.MenuItem;
import com.quickbite.dao.MenuItemRepository;
import com.quickbite.dao.OrderRepository;
import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderItem;
import com.quickbite.ordering.OrderStatus;
import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import com.quickbite.tests.shared.TestFixtures;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuickBiteIntegrationTest
@Transactional
class RepositoryMappingTest {
    @Autowired
    MenuItemRepository menuItems;

    @Autowired
    OrderRepository orders;

    @Autowired
    EntityManager entityManager;

    @Test
    void generatedIdPreservesHashSetMembership() {
        MenuItem item = new MenuItem(1L, "Coffee", TestFixtures.eur("3.00"), true);
        Set<MenuItem> favourites = new HashSet<>();
        favourites.add(item);
        menuItems.saveAndFlush(item);
        entityManager.clear();

        assertTrue(item.getId() != null);
        assertTrue(favourites.contains(item));
        assertTrue(favourites.contains(menuItems.findById(item.getId()).orElseThrow()));
    }

    @Test
    void persistsMenuItemPriceAndReservedPortions() {
        MenuItem coffee = new MenuItem(1L, "Coffee", TestFixtures.eur("3.00"), true, 20);
        MenuItem item = menuItems.saveAndFlush(coffee);
        entityManager.clear();

        MenuItem loaded = menuItems.findById(item.getId()).orElseThrow();
        assertEquals(TestFixtures.eur("3.00"), loaded.getPrice());
        assertTrue(loaded.tryReserve(2));
        entityManager.flush();
        entityManager.clear();

        assertEquals(18, menuItems.findById(item.getId()).orElseThrow().getPortionsLeft());
    }

    @Test
    void persistsOrderStatusAndOrderedItemSnapshots() {
        List<OrderItem> items = List.of(
                new OrderItem(101L, "Plov", TestFixtures.eur("8.50"), 2),
                new OrderItem(102L, "Green tea", TestFixtures.eur("2.20"), 1));
        Instant placedAt = Instant.parse("2026-12-20T12:00:00Z");
        Order order = new Order(1L, TestFixtures.ALICE_ID, TestFixtures.aliceHome(), items, placedAt);
        order.accept();
        orders.saveAndFlush(order);
        Long id = order.getId();
        entityManager.clear();

        Order loaded = orders.findById(id).orElseThrow();
        assertEquals(OrderStatus.ACCEPTED, loaded.getStatus());
        assertEquals(placedAt, loaded.getPlacedAt());
        assertEquals(items, loaded.getItems());
        assertEquals(TestFixtures.eur("19.20"), loaded.getTotal());
    }
}
