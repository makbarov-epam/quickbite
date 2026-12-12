package com.quickbite;

import com.quickbite.exceptions.IllegalOrderTransitionException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderLifecycleTest {

    @Test
    void deliveredOrderCannotGoBackToPlaced() {
        Order order = new Order(
                1,
                1,
                List.of(new OrderItem(1, "Item", Money.of("1.00", "USD"), 1)),
                LocalDateTime.now());
        order.accept();
        order.startPreparing();
        order.pickUp();
        order.deliver();
        assertThrows(IllegalOrderTransitionException.class, () -> order.setStatus(OrderStatus.PLACED));
    }

}
