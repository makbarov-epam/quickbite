package com.quickbite;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class SalesReport {

    private final OrderService orderService;

    public SalesReport(OrderService orderService) {
        this.orderService = orderService;
    }

    public Map<Long, Money> revenueByRestaurant(LocalDate localDay) {
        return this.orderService.getOrders().stream()
                .filter(order -> order.getStatus().equals(OrderStatus.DELIVERED))
                    .filter(order -> localDayOf(order).equals(localDay))
                .collect(Collectors.toMap(
                        Order::getRestaurantId,
                        Order::getTotal,
                        Money::plus,
                        TreeMap::new));
    }

    public Map<OrderStatus, Long> countByStatus() {
        return this.orderService.getOrders()
                .stream()
                .collect(Collectors.groupingBy(
                            Order::getStatus,
                            () -> new EnumMap<>(OrderStatus.class),
                            Collectors.counting()
                ));
    }
    private LocalDate localDayOf(Order order) {
        ZoneId zone = orderService.findRestaurant(order.getRestaurantId()).getZone();
        return order.getPlacedAt().atZone(zone).toLocalDate();
    }

}
