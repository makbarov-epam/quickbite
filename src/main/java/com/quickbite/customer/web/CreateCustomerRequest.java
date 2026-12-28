package com.quickbite.customer.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 100)
        String name,
        @NotBlank @Email @Size(max = 254)
        String email,
        @NotBlank @Size(max = 30)
        String phone
) {
}
