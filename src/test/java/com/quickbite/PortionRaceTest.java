package com.quickbite;

import com.quickbite.exceptions.ItemUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;

import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;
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

    @BeforeEach
    void setUp() {
        service = new OrderService(Clock.systemDefaultZone());
        service.addRestaurant(new Restaurant(1, "Plov House", "12 Market St", ZoneId.of("+05:00"), new OpeningHours(LocalTime.of(0, 0), LocalTime.MAX)));
        service.addMenuItem(new MenuItem(101, 1, "Plov", Money.of("8.50", "USD"), 20));
    }

    @RepeatedTest(20)
    void neverSellsMoreThanTheDailyPortions() throws Exception {
        // catalog with Friday plov (110), 20 portions; one OrderService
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
//        assertEquals(0, catalog.menuItem(110L).getPortionsLeft(), "portions left");
//        assertEquals(20, orders.count(), "orders stored (ids never collided)");

    }
}