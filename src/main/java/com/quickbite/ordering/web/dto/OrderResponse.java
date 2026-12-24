package com.quickbite.ordering.web.dto;

import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderStatus;
import com.quickbite.shared.web.MoneyDto;

import java.time.Instant;
import java.util.List;

public record OrderResponse(long id,
                            long restaurantId,
                            OrderStatus status,
                            List<OrderLineResponse> items,
                            MoneyDto total, Instant placedAt) {
    static public OrderResponse of(Order o) {
        return new OrderResponse(o.getId(),
                o.getRestaurantId(),
                o.getStatus(),
                o.getItems().stream().map(OrderLineResponse::of).toList(),
                MoneyDto.of(o.getTotal()),
                o.getPlacedAt());
    }
}
