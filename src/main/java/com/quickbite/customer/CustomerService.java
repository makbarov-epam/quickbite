package com.quickbite.customer;

import com.quickbite.shared.Address;
import com.quickbite.shared.exceptions.NotFoundException;
import com.quickbite.dao.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepo;

    public CustomerService(CustomerRepository customerRepo) {
        this.customerRepo = customerRepo;
    }


    @Transactional
    public Customer register(Customer customer) {
        return this.customerRepo.save(customer);
    }

    @Transactional
    public CustomerAddress addAddress(long customerId, String label, Address address) {
        Customer customer = find(customerId);
        CustomerAddress added = customer.addAddress(label, address);
        customerRepo.flush();
        return added;
    }

    @Transactional
    public CustomerAddress updateAddress(long customerId, long addressId, String label, Address address) {
        CustomerAddress existing = find(customerId).address(addressId);
        existing.setLabel(label);
        existing.changeTo(address);
        return existing;
    }

    @Transactional(readOnly = true)
    public Address deliveryAddress(long customerId, long addressId) {
        return find(customerId).address(addressId).getAddress();
    }

    @Transactional(readOnly = true)
    public Customer find(long customerId) {
        return customerRepo.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer", customerId));
    }
}
