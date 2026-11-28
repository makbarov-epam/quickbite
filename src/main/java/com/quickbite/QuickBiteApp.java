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
        service.addMenuItem(new MenuItem(101, 1, "Plov", 8.50, true));
        service.addMenuItem(new MenuItem(102, 1, "Green tea", 2.20, true));
        service.addMenuItem(new MenuItem(103, 1, "Samsa", 1.90, false));
        Order order = service.placeOrder(1, Map.of(101L, 2, 102L, 1));

        System.out.println("Placed: " + order);
        service.updateStatus(order.getId(), OrderStatus.ACCEPTED);
        service.updateStatus(order.getId(), OrderStatus.PREPARING);

        System.out.println("Updated: " + service.findOrder(order.getId()));
        for (OrderItem item : order.getItems()) {
            System.out.printf(" %d x %-10s %6.2f%n",
                    item.getQuantity(),
                    item.getMenuItem().getName(),
                    item.getLineTotal());
        }
        System.out.printf(" TOTAL %6.2f%n", order.getTotal());
    }
}
