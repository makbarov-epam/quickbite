package com.quickbite.exceptions;

import com.quickbite.OrderStatus;

public class IllegalOrderTransitionException extends QuickBiteException {
    private final OrderStatus from;
    private final OrderStatus to;
    public IllegalOrderTransitionException(Long orderId, OrderStatus from, OrderStatus to) {
        super("Order " + orderId + " cannot go from " + from + " to " + to);
        this.from = from;
        this.to = to;
    }
    public OrderStatus getFrom() {
        return from;
    }
    public OrderStatus getTo() {
        return to;
    }
}
