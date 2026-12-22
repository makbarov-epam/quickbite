package com.quickbite.shared.web;

import com.quickbite.catalog.MenuItem;

public record MenuItemResponse(long id, String name, MoneyDto price, boolean available) {
    static public MenuItemResponse of(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getName(),
                MoneyDto.of(item.getPrice()), item.isAvailable());
    }
}
