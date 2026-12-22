package com.quickbite.config;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.Restaurant;
import com.quickbite.dao.InMemoryRepository;
import com.quickbite.dao.MenuItemDAO;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.dao.RestaurantDAO;
import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderService;
import com.quickbite.reporting.SalesReport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
public class QuickBiteConfig {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    InMemoryRepository<Restaurant, Long> restaurantRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    InMemoryRepository<MenuItem, Long> menuItemRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    InMemoryRepository<Order, Long> orderRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    MenuCatalog menuCatalog(RestaurantDAO restaurantDAO, MenuItemDAO menuItemDAO) {
        return new MenuCatalog(restaurantDAO, menuItemDAO);
    }

    @Bean
    OrderService orderService(MenuCatalog catalog, OrdersDAO ordersDAO, Clock clock) {
        return new OrderService(catalog, ordersDAO, clock);
    }

    @Bean
    SalesReport salesReport(MenuCatalog catalog, OrdersDAO ordersDAO) {
        return new SalesReport(catalog, ordersDAO);
    }
}
