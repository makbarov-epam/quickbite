package com.quickbite.ordering.web.dto;

import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderStatus;
import com.quickbite.shared.web.MoneyDto;

import java.time.Instant;
import java.util.List;

public record OrderResponse(long id,
                            long restaurantId,
                            long customerId,
                            DeliveryAddressResponse deliveryAddress,
                            OrderStatus status,
                            List<OrderLineResponse> items,
                            MoneyDto total, Instant placedAt) {
    static public OrderResponse of(Order o) {
        return new OrderResponse(o.getId(),
                o.getRestaurantId(),
                o.getCustomerId(),
                DeliveryAddressResponse.of(o.getDeliveryAddress()),
                o.getStatus(),
                o.getItems().stream().map(OrderLineResponse::of).toList(),
                MoneyDto.of(o.getTotal()),
                o.getPlacedAt());
    }

    public record DeliveryAddressResponse(String street, String city, String postalCode, String instructions) {
        static DeliveryAddressResponse of(com.quickbite.shared.Address a) {
            return new DeliveryAddressResponse(a.street(), a.city(), a.postalCode(), a.instructions());
        }
    }
}
