package com.quickbite.customer.web;

import com.quickbite.customer.Customer;

public record CustomerResponse(long id,
                               String name,
                               String email,
                               String phone) {

    public static CustomerResponse of(Customer customer) {
        return new CustomerResponse(customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone());
    }

}
