package com.example.retailorder.service;

import com.example.retailorder.model.Customer;
import com.example.retailorder.repository.CustomerRepository;
import com.example.retailorder.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {

        this.customerRepository = customerRepository;
    }

    // Get all customers
    public List<Customer> getAllCustomers() {

        return customerRepository.findAll();
    }

    // Get customer by ID
    public Customer getCustomerById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found with id: " + id));
    }

    // Create customer
    public Customer createCustomer(Customer customer) {

        return customerRepository.save(customer);
    }

    // Update customer
    public Customer updateCustomer(Long id, Customer updatedCustomer) {

        Customer customer = getCustomerById(id);

        customer.setFirstName(updatedCustomer.getFirstName());
        customer.setLastName(updatedCustomer.getLastName());
        customer.setEmail(updatedCustomer.getEmail());
        customer.setPhone(updatedCustomer.getPhone());
        customer.setAddress(updatedCustomer.getAddress());

        return customerRepository.save(customer);
    }

    // Delete customer
    public void deleteCustomer(Long id) {

        Customer customer = getCustomerById(id);

        customer.setActive(false);

        customerRepository.save(customer);
    }

}
