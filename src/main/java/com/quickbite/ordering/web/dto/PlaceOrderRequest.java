package com.quickbite.ordering.web.dto;

import com.quickbite.shared.DistinctMenuItems;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record PlaceOrderRequest(
        @NotNull
        Long restaurantId,
        @NotNull @Positive
        Long customerId,
        @NotNull @Positive
        Long deliveryAddressId,
        @NotEmpty @Size(max = 20) @DistinctMenuItems
        List<@NotNull @Valid OrderLineRequest> items) {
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


