package com.quickbite;

import java.time.LocalTime;
import java.util.Map;

public final class QuickBiteApp {
    private QuickBiteApp() {
    }

    public static void main(String[] args) {
        OrderService service = new OrderService();
        Restaurant plovHouse = new Restaurant(1, "Plov House", "12 Market St", LocalTime.of(0, 0), LocalTime.MAX);
        service.addRestaurant(plovHouse);
        service.addMenuItem(new MenuItem(101, 1, "Plov", Money.of("9.90", "USD"), true));

        service.addMenuItem(new MenuItem(102, 1, "Green tea", Money.of("2.20", "USD"), true));
        service.addMenuItem(new MenuItem(103, 1, "Samsa", Money.of("1.90", "USD"), false));
        Order order = service.placeOrder(1, Map.of(101L, 2, 102L, 1));

        System.out.println("Placed: " + order);
        service.updateStatus(order.getId(), OrderStatus.ACCEPTED);
        service.updateStatus(order.getId(), OrderStatus.PREPARING);

        System.out.println("Updated: " + service.findOrder(order.getId()));
        for (OrderItem item : order.getItems()) {
            System.out.printf(" %d x %-10s %s %n",
                    item.getQuantity(),
                    item.getMenuItem().getName(),
                    item.getLineTotal());
        }
    }
}
