package com.quickbite.tests.shared;

import com.quickbite.ordering.OrderLimits;
import com.quickbite.shared.Money;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public final class TestFixtures {
    public static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    private TestFixtures() {
    }

    public static Money eur(String amount) {
        return Money.of(amount, "EUR");
    }

    public static OrderLimits limits() {
        return new OrderLimits(20, 50);
    }

    public static Clock fixedClock(String isoInstant) {
        return Clock.fixed(Instant.parse(isoInstant), ZoneOffset.UTC);
    }

}
