package com.quickbite.config;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.catalog.MenuItem;
import com.quickbite.catalog.OpeningHours;
import com.quickbite.catalog.Restaurant;
import com.quickbite.ordering.OrderService;
import com.quickbite.reporting.SalesReport;
import com.quickbite.shared.Money;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;

@Component
@ConditionalOnProperty(
        prefix = "quickbite.demo-data",
        name = "enabled",
        havingValue = "true")
public class DemoRunner implements ApplicationRunner {

    private final MenuCatalog menuCatalog;
    private final OrderService service;
    private final SalesReport salesReport;
    private final Clock clock;

    public DemoRunner(MenuCatalog menuCatalog, OrderService service, SalesReport salesReport, Clock clock) {
        this.menuCatalog = menuCatalog;
        this.service = service;
        this.salesReport = salesReport;
        this.clock = clock;
    }

    @PostConstruct
    void postCostructRun() {
        System.out.println("Post Construct called ..");
    }

    @PreDestroy
    void preDestroyRun() {
        System.out.println("Pre Destroy called ..");
    }

    @EventListener(ApplicationReadyEvent.class)
    void appReadyRun() {
        System.out.println("App ready event called ..");
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        seed(menuCatalog);

//        Order order = service.placeOrder(1, Map.of(101L, 2, 102L, 1));

//        System.out.println("Placed: " + order);

//        service.accept(order.getId());
//        service.startPreparing(order.getId());
//
//        System.out.println("Updated: " + service.findOrder(order.getId()));

//        for (OrderItem item : order.getItems()) {
//            System.out.printf(" %d x %-10s %s %n",
//                    item.quantity(),
//                    item.name(),
//                    item.lineTotal());
//        }

        Map<Long, Money> report = salesReport.revenueByRestaurant(LocalDate.now(clock));

        System.out.println(report);

    }

    private static void seed(MenuCatalog catalog) {
        catalog.addRestaurant(new Restaurant(1L, "Plov House", "12 Market St",
                ZoneId.of("Europe/Berlin"), OpeningHours.ALL_DAY));
        catalog.addRestaurant(new Restaurant(2L, "Night Noodles", "3 Station Rd",
                ZoneId.of("Europe/Berlin"),
                new OpeningHours(LocalTime.of(18, 0), LocalTime.of(2, 0))));
        catalog.addMenuItem(new MenuItem(101L, 1, "Plov", Money.of("8.50", "EUR"), true, 20));
        catalog.addMenuItem(new MenuItem(102L, 1, "Green tea", Money.of("2.20", "EUR"), true));
        catalog.addMenuItem(new MenuItem(103L, 1, "Samsa", Money.of("1.90", "EUR"), false));
        catalog.addMenuItem(new MenuItem(201L, 2, "Ramen", Money.of("11.90", "EUR"), true));
    }
}
