package com.quickbite.shared.web;

import com.quickbite.catalog.Restaurant;

import java.time.Instant;
import java.time.LocalTime;

public record RestaurantDetails(long id, String name, String address, String timeZone, LocalTime opens,
                                LocalTime closes, boolean openNow) {
    public static RestaurantDetails of(Restaurant r, Instant now) {
        return new RestaurantDetails(r.getId(),
                    r.getName(), r.getAddress(),
                    r.getZone().getId(),r.getHours().opens(),
                    r.getHours().closes(), r.isOpenAt(now));
    }
}