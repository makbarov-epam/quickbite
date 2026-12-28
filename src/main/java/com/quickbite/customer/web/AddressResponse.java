package com.quickbite.customer.web;

import com.quickbite.customer.CustomerAddress;

public record AddressResponse(long id,
                              String label,
                              String street,
                              String city,
                              String postalCode,
                              String instructions) {

    public static AddressResponse of(CustomerAddress a) {
        return new AddressResponse(a.getId(), a.getLabel(),
                a.getAddress().street(), a.getAddress().city(),
                a.getAddress().postalCode(), a.getAddress().instructions());
    }
}
