package com.quickbite.tests.unit;

import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderItem;
import com.quickbite.ordering.OrderStatus;
import com.quickbite.shared.exceptions.IllegalOrderTransitionException;
import com.quickbite.shared.Address;
import com.quickbite.shared.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderLifecycleTest {

    @Test
    void deliveredOrderCannotGoBackToPlaced() {
        Order order = new Order(
                1L,
                1,
                1L,
                new Address("1 Old St", "Berlin", "10115", null),
                List.of(new OrderItem(1, "Item", Money.of("1.00", "USD"), 1)), Instant.now());
        order.accept();
        order.startPreparing();
        order.pickUp();
        order.deliver();
        assertThrows(IllegalOrderTransitionException.class, () -> order.setStatus(OrderStatus.PLACED));
    }

}
