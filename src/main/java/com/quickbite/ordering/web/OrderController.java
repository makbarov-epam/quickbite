package com.quickbite.ordering.web;

import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderService;
import com.quickbite.ordering.web.dto.OrderResponse;
import com.quickbite.ordering.web.dto.PlaceOrderRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    ResponseEntity<OrderResponse> place(@Valid @RequestBody PlaceOrderRequest request) {
        Order order = orderService.placeOrder(new PlaceOrderCommand(
                request.restaurantId(),
                request.customerId(),
                request.deliveryAddressId(),
                request.quantitiesByMenuItemId()));

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(order.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(OrderResponse.of(order));
    }

    @GetMapping("/{id}")
    OrderResponse get(@PathVariable long id) {
        return OrderResponse.of(orderService.findOrder(id));
    }
}
