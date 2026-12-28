package com.quickbite.shared;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Address(
        @Column(name = "street", nullable = false)
        String street,
        @Column(name = "city", nullable = false)
        String city,
        @Column(name = "postal_code", nullable = false)
        String postalCode,
        String instructions
) {
}
