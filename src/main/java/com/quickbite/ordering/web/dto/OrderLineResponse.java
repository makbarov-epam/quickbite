package com.quickbite.ordering.web.dto;

import com.quickbite.ordering.OrderItem;
import com.quickbite.shared.web.MoneyDto;

public record OrderLineResponse(long menuItemId, String name, MoneyDto unitPrice, int quantity, MoneyDto lineTotal) {
    static OrderLineResponse of(OrderItem i) {
        return new OrderLineResponse(i.menuItemId(), i.name(), MoneyDto.of(i.unitPrice()), i.quantity(), MoneyDto.of(i.lineTotal()));
    }
}
