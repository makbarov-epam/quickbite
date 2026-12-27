package com.quickbite.reporting;

import com.quickbite.catalog.MenuCatalog;
import com.quickbite.dao.OrderRepository;
import com.quickbite.shared.Money;
import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderStatus;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class SalesReport {

    private final MenuCatalog menuCatalog;
    private final OrderRepository ordersDAO;


    public SalesReport(MenuCatalog catalog, OrderRepository ordersDAO) {
        this.menuCatalog = catalog;
        this.ordersDAO = ordersDAO;
    }

    public Map<Long, Money> revenueByRestaurant(LocalDate localDay) {
        return this.ordersDAO.findAll().stream()
                .filter(order -> order.getStatus().equals(OrderStatus.DELIVERED))
                .filter(order -> localDayOf(order).equals(localDay))
                .collect(Collectors.toMap(
                        Order::getRestaurantId,
                        Order::getTotal,
                        Money::plus,
                        TreeMap::new));
    }

    public Map<OrderStatus, Long> countByStatus() {
        return this.ordersDAO.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                            Order::getStatus,
                            () -> new EnumMap<>(OrderStatus.class),
                            Collectors.counting()
                ));
    }
    private LocalDate localDayOf(Order order) {
        ZoneId zone = menuCatalog.findRestaurant(order.getRestaurantId()).getZone();
        return order.getPlacedAt().atZone(zone).toLocalDate();
    }

}
