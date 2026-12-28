package com.quickbite.customer.web;

import com.quickbite.shared.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank @Size(max = 50)
        String label,
        @NotBlank @Size(max = 200)
        String street,
        @NotBlank @Size(max = 100)
        String city,
        @NotBlank @Size(max = 20)
        String postalCode,
        @Size(max = 500)
        String instructions
) {
    public Address toAddress() {
        return new Address(street, city, postalCode, instructions);
    }
}
