package com.quickbite.catalog;

import jakarta.persistence.Embeddable;

import java.time.LocalTime;
import java.util.Objects;

@Embeddable
public record OpeningHours(LocalTime opens, LocalTime closes) {
    public static final OpeningHours ALL_DAY = new OpeningHours(LocalTime.MIDNIGHT, LocalTime.MIDNIGHT);

    public OpeningHours {
        Objects.requireNonNull(opens, "opens");
        Objects.requireNonNull(closes, "closes");
    }
    public boolean contains(LocalTime time) {
        if (opens.equals(closes)) {
            return opens.equals(LocalTime.MIDNIGHT);
        }
        if (closes.isBefore(opens)) {
            // Overnight shift, e.g. 22:00 -> 06:00
            return !time.isBefore(opens) || time.isBefore(closes);
        }
        return !time.isBefore(opens) && time.isBefore(closes);
    }
}