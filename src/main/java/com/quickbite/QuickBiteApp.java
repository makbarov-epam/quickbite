package com.quickbite;

import java.time.*;
import java.util.Map;

public final class QuickBiteApp {

    private QuickBiteApp() {
    }

    public static void main(String[] args) {

        OrderService service = new OrderService(Clock.systemUTC());
        Restaurant plovHouse = new Restaurant(1, "Plov House", "12 Market St",  ZoneId.of("+05:00"), new OpeningHours(LocalTime.of(9, 0), LocalTime.of(18, 0)));
        service.addRestaurant(plovHouse);
        service.addMenuItem(new MenuItem(101, 1, "Plov", Money.of("9.90", "USD"), true));

        service.addMenuItem(new MenuItem(102, 1, "Green tea", Money.of("2.20", "USD"), true));
        service.addMenuItem(new MenuItem(103, 1, "Samsa", Money.of("1.90", "USD"), false));
        Order order = service.placeOrder(1, Map.of(101L, 2, 102L, 1));

        System.out.println("Placed: " + order);

        service.accept(order.getId());
        service.startPreparing(order.getId());

        System.out.println("Updated: " + service.findOrder(order.getId()));

        for (OrderItem item : order.getItems()) {
            System.out.printf(" %d x %-10s %s %n",
                    item.quantity(),
                    item.name(),
                    item.lineTotal());
        }

        SalesReport salesReport = new SalesReport(service);
        Map<Long, Money> report = salesReport.revenueByRestaurant(LocalDate.of(2026, 12, 19));

        System.out.println(report);

    }
}
