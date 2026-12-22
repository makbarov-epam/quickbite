package com.quickbite.ordering.web.dto;

public record OrderLineRequest(Long menuItemId, Integer quantity) {
}
