package com.shruti.orderplatform.service;

import com.shruti.orderplatform.entity.Customer;
import com.shruti.orderplatform.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Customer registerCustomer(Customer customer) {
        // Check duplicate email before saving
        customerRepository.findByEmail(customer.getEmail())
                .ifPresent(c -> {
                    throw new RuntimeException("Email already registered: "
                            + customer.getEmail());
                });
        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}