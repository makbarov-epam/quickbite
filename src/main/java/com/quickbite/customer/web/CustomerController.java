package com.quickbite.customer.web;

import com.quickbite.customer.Customer;
import com.quickbite.customer.CustomerAddress;
import com.quickbite.customer.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    ResponseEntity<CustomerResponse> register(@Valid @RequestBody CreateCustomerRequest request) {
        Customer customer = customerService.register(
                new Customer(request.name(), request.email(), request.phone()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(customer.getId()).toUri();
        return ResponseEntity.created(location).body(CustomerResponse.of(customer));
    }

    @GetMapping("/{id}")
    CustomerResponse get(@PathVariable long id) {
        return CustomerResponse.of(customerService.find(id));
    }

    @PostMapping("/{id}/addresses")
    ResponseEntity<AddressResponse> addAddress(@PathVariable long id,
                                               @Valid @RequestBody AddressRequest request) {
        CustomerAddress added = customerService.addAddress(id, request.label(), request.toAddress());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{addressId}").buildAndExpand(added.getId()).toUri();
        return ResponseEntity.created(location).body(AddressResponse.of(added));
    }

    @PutMapping("/{id}/addresses/{addressId}")
    AddressResponse updateAddress(@PathVariable long id,
                                  @PathVariable long addressId,
                                  @Valid @RequestBody AddressRequest request) {
        return AddressResponse.of(customerService.updateAddress(id, addressId, request.label(), request.toAddress()));
    }
}
