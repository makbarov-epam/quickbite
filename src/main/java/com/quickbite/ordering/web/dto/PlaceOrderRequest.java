package com.quickbite.ordering.web.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record PlaceOrderRequest(Long restaurantId, List<OrderLineRequest> items) {
    /**
     * Duplicate lines for the same item are merged; order of first appearance is kept.
     */
    public Map<Long, Integer> quantitiesByMenuItemId() {
        return items.stream().collect(
                Collectors.toMap(OrderLineRequest::menuItemId,
                OrderLineRequest::quantity,
                        Integer::sum,
                        LinkedHashMap::new));
    }
}


