package com.quickbite.shared.exceptions;

public class RestaurantClosedException extends QuickBiteException {
    public RestaurantClosedException(String restaurantName) {
        super("Restaurant is closed: " + restaurantName);
    }
}