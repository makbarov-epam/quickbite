package com.quickbite.shared.web;

import com.quickbite.catalog.Restaurant;

import java.time.Instant;

public record RestaurantSummary(long id, String name, String address, boolean openNow) {
    static  public RestaurantSummary of(Restaurant restaurant, Instant now) {
        return new RestaurantSummary(restaurant.getId(), restaurant.getName(), restaurant.getAddress(), restaurant.isOpenAt(now));
    }
}
