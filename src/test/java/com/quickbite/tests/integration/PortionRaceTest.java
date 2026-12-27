package com.quickbite.tests.integration;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.ordering.OrderService;
import com.quickbite.shared.exceptions.ItemUnavailableException;
import com.quickbite.tests.shared.TestFixtures;
import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuickBiteIntegrationTest
public class PortionRaceTest {
    @Autowired
    MenuCatalog catalog;

    private OrderService service;
    private MenuItem plov;
    private int originalPortions;

    @BeforeEach
    void setUp() {
        service = new OrderService(catalog, new OrdersDAO(), TestFixtures.fixedClock("2026-12-20T12:00:00Z"), TestFixtures.limits());
        plov = catalog.findMenuItem(101L);
        originalPortions = plov.getPortionsLeft();
        plov.release(20 - plov.getPortionsLeft());
        catalog.addMenuItem(plov);
    }

    @AfterEach
    void restorePortions() {
        MenuItem item = catalog.findMenuItem(101L);
        item.release(originalPortions - item.getPortionsLeft());
        catalog.addMenuItem(item);
    }

    @RepeatedTest(20)
    void neverSellsMoreThanTheDailyPortions() throws Exception {
        int customers = 200;
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger soldOut = new AtomicInteger();
        CountDownLatch startGun = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(32);
        List<Future<Void>> results = new ArrayList<>();
        try (pool) {
            for (int i = 0; i < customers; i++) {
                results.add(pool.submit(() -> {
                    startGun.await(); // everyone starts at once

                    try {
                        service.placeOrder(1, Map.of(101L, 1));
                        succeeded.incrementAndGet();
                    } catch (ItemUnavailableException e) {
                        soldOut.incrementAndGet();
                    }
                    return null;
                }));
            }
            startGun.countDown();
        }

        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        for (Future<Void> result : results) {
            result.get();
        }
        assertEquals(20, succeeded.get(), "orders accepted");
        assertEquals(customers - 20, soldOut.get(), "orders rejected as sold out");
        assertEquals(0, catalog.findMenuItem(101L).getPortionsLeft(), "portions left");
        assertEquals(20, service.getOrders().size(), "orders stored (ids never collided)");

    }
}