package com.quickbite.ordering.web;

import java.util.Map;

public record PlaceOrderCommand(long restaurantId,
                                long customerId,
                                long deliveryAddressId,
                                Map<Long, Integer> quantitiesByMenuItemId
) {
}
