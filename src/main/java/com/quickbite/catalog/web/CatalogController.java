package com.quickbite.catalog.web;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.shared.web.MenuItemResponse;
import com.quickbite.shared.web.RestaurantDetails;
import com.quickbite.shared.web.RestaurantSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;
import java.util.List;


@RestController
@RequestMapping("/api/restaurants")
public class CatalogController {
    private final MenuCatalog catalog;
    private final Clock clock;

    CatalogController(MenuCatalog catalog, Clock clock) {
        this.catalog = catalog;
        this.clock = clock;
    }

    @GetMapping
    List<RestaurantSummary> list() {
        Instant now = clock.instant();
        return catalog.restaurants().stream().map(r -> RestaurantSummary.of(r, now)).toList();
    }

    @GetMapping("/{id}")
    RestaurantDetails get(@PathVariable long id) {
        return RestaurantDetails.of(catalog.findRestaurant(id), clock.instant());
    }

    @GetMapping("/{id}/menu")
    List<MenuItemResponse> menu(@PathVariable long id) {
        catalog.findRestaurant(id);
        return catalog.menuOf(id).stream().map(MenuItemResponse::of).toList();
    }

}
