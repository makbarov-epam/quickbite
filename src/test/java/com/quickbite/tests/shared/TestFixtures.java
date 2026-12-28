package com.quickbite.tests.shared;

import com.quickbite.ordering.OrderLimits;
import com.quickbite.ordering.web.PlaceOrderCommand;
import com.quickbite.shared.Address;
import com.quickbite.shared.Money;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

public final class TestFixtures {
    public static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    private TestFixtures() {
    }

    public static Money eur(String amount) {
        return Money.of(amount, "EUR");
    }

    /** Demo data: Alice (customer 1) with Home address 1. */
    public static final long ALICE_ID = 1L;
    public static final long ALICE_HOME_ID = 1L;

    public static Address aliceHome() {
        return new Address("1 Old St", "Berlin", "10115", null);
    }

    public static PlaceOrderCommand order(long restaurantId, Map<Long, Integer> quantities) {
        return new PlaceOrderCommand(restaurantId, ALICE_ID, ALICE_HOME_ID, quantities);
    }

    public static OrderLimits limits() {
        return new OrderLimits(20, 50);
    }

    public static Clock fixedClock(String isoInstant) {
        return Clock.fixed(Instant.parse(isoInstant), ZoneOffset.UTC);
    }

}
