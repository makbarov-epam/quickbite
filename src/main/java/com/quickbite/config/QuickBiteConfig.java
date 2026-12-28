package com.quickbite.config;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.Restaurant;
import com.quickbite.customer.CustomerService;
import com.quickbite.dao.*;
import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderLimits;
import com.quickbite.ordering.OrderService;
import com.quickbite.reporting.SalesReport;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(QuickBiteProperties.class)
public class QuickBiteConfig {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    MenuCatalog menuCatalog(RestaurantRepository restaurantRepo, MenuItemRepository menuItemRepo) {
        return new MenuCatalog(restaurantRepo, menuItemRepo);
    }

    @Bean
    OrderService orderService(MenuCatalog catalog, OrderRepository ordersDAO, CustomerService customers, Clock clock, OrderLimits limits) {
        return new OrderService(catalog, ordersDAO, customers, clock, limits);
    }

    @Bean
    SalesReport salesReport(MenuCatalog catalog, OrderRepository ordersDAO) {
        return new SalesReport(catalog, ordersDAO);
    }

    @Bean
    OrderLimits orderLimits(QuickBiteProperties properties) {
        return new OrderLimits(properties.orders().maxLines(),
                properties.orders().maxQuantityPerLine());
    }
}
