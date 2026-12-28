package com.quickbite.tests.integration;

import com.quickbite.customer.CustomerService;
import com.quickbite.dao.OrderRepository;
import com.quickbite.ordering.OrderService;
import com.quickbite.ordering.web.PlaceOrderCommand;
import com.quickbite.shared.Address;
import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuickBiteIntegrationTest
@Transactional
class DeliveryAddressSnapshotIT {

    @Autowired
    OrderService orderService;
    @Autowired
    CustomerService customers;
    @Autowired
    OrderRepository orders;
    @Autowired
    EntityManager entityManager;

    @Test
    void editingAnAddressDoesNotMoveOldOrders() {
        long orderId = orderService.placeOrder(new PlaceOrderCommand(1, 1, 1, Map.of(102L, 1))).getId();

        customers.updateAddress(1, 1, "label", new Address("99 New St", "Berlin", "10115", null));
        entityManager.flush();
        entityManager.clear();

        Address shippedTo = orders.findById(orderId).orElseThrow().getDeliveryAddress();
        assertEquals("1 Old St", shippedTo.street());   // Alice's original street from R__demo_data
    }
}

