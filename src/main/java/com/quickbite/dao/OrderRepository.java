package com.quickbite.dao;

import com.quickbite.ordering.Order;
import com.quickbite.ordering.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);
}
