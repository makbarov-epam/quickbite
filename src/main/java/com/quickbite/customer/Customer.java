package com.quickbite.customer;

import com.quickbite.shared.Address;
import com.quickbite.shared.exceptions.NotFoundException;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String phone;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerAddress> customerAddresses = new ArrayList<>();

    protected Customer() {
    }

    public Customer(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public CustomerAddress addAddress(String label, Address address) {
        CustomerAddress a = new CustomerAddress(this, label, address);
        customerAddresses.add(a);
        return a;
    }

    public CustomerAddress address(long addressId) {
        return customerAddresses.stream()
                .filter(a -> a.getId() == addressId)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Address", addressId));
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

}
