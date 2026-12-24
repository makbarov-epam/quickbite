package com.quickbite.tests.ordering;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.ordering.OrderService;
import com.quickbite.shared.exceptions.ItemUnavailableException;
import com.quickbite.tests.support.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PortionRaceTest {

    private OrderService service;
    private MenuItem plov;

    @BeforeEach
    void setUp() {
        MenuCatalog catalog = TestFixtures.catalog();
        service = new OrderService(catalog, new OrdersDAO(), TestFixtures.fixedClock("2026-12-20T12:00:00Z"), TestFixtures.limits());
        plov = new MenuItem(101L, 1, "Plov", TestFixtures.eur("8.50"), true, 20);
        catalog.addMenuItem(plov);
    }

    @RepeatedTest(20)
    void neverSellsMoreThanTheDailyPortions() throws Exception {
        int customers = 200;
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger soldOut = new AtomicInteger();
        CountDownLatch startGun = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(32);
        try (pool) {
            for (int i = 0; i < customers; i++) {
                pool.submit(() -> {
                    startGun.await(); // everyone starts at once

                    try {
                        service.placeOrder(1, Map.of(101L, 1));
                        succeeded.incrementAndGet();
                    } catch (ItemUnavailableException e) {
                        soldOut.incrementAndGet();
                    }
                    return null;
                });
            }
            startGun.countDown();
        }

        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(20, succeeded.get(), "orders accepted");
        assertEquals(customers - 20, soldOut.get(), "orders rejected as sold out");
        assertEquals(0, plov.getPortionsLeft(), "portions left");
        assertEquals(20, service.getOrders().size(), "orders stored (ids never collided)");

    }
}