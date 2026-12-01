package com.aravind.pharmacy.customer;

import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    @Transactional
    public Customer createOrGetCustomer(String name, String contactNumber, String email, String address) {
        // If customer with this phone number already exists, return existing one
        return customerRepository.findByContactNumber(contactNumber)
                .orElseGet(() -> customerRepository.save(new Customer(name, contactNumber, email, address)));
    }
}
