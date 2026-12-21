package com.quickbite;

import com.quickbite.dao.MenuItemDAO;
import com.quickbite.dao.OrdersDAO;
import com.quickbite.dao.RestaurantDAO;

import java.time.*;
import java.util.Map;

public final class QuickBiteApp {

    private QuickBiteApp() {
    }

    public static void main(String[] args) {
        Clock clock = Clock.systemUTC();
        OrdersDAO ordersDAO = new OrdersDAO();
        RestaurantDAO restaurantDAO = new RestaurantDAO();
        MenuItemDAO menuItemDAO = new MenuItemDAO();

        MenuCatalog menuCatalog = new MenuCatalog(restaurantDAO, menuItemDAO);
        OrderService service = new OrderService(menuCatalog, ordersDAO, clock);

        seed(menuCatalog);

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
