package com.quickbite.customer;

import com.quickbite.shared.Address;
import jakarta.persistence.*;

@Entity
public class CustomerAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    private String label;

    @Embedded
    private Address address;

    protected CustomerAddress() {
    }

    public CustomerAddress(Customer customer, String label, Address address) {
        this.customer = customer;
        this.label = label;
        this.address = address;
    }

    public void changeTo(Address address) {
        this.address = address;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }
    
    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
