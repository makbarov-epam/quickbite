package com.quickbite.tests.application;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.ordering.OrderService;
import com.quickbite.tests.support.QuickBiteIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

@QuickBiteIntegrationTest
public class QuickBiteApplicationTests {
    @Autowired
    MenuCatalog catalog;
    @Autowired
    OrderService orderService;
    @Autowired
    ApplicationContext context;

    @Test
    void oneGraphWithSharedSingletons() {
        assertSame(catalog, context.getBean(MenuCatalog.class));
        assertEquals("Plov House", catalog.findRestaurant(1L).getName()); // DemoRunner ran
        assertEquals(1, context.getBeansOfType(OrderService.class).size());
    }
}
