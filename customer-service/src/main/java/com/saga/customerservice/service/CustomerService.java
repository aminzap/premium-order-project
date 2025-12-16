package com.saga.customerservice.service;

import com.saga.customerservice.dto.CustomerDTO;
import com.saga.customerservice.entity.Customer;
import com.saga.customerservice.enums.CustomerType;
import com.saga.customerservice.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * Creates a new customer via the API.
     *
     * @param dto The DTO containing customer data
     * @return The saved Customer entity
     */
    @Transactional
    public Customer createCustomer(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setUuid(UUID.randomUUID());
        customer.setName(dto.getName());
        customer.setType(dto.getType());

        log.info("Creating customer: {}", customer.getUuid());
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    /**
     * Gets the customer's type for the saga.
     * This is the main "action" step for this service.
     *
     * @param customerUUID The ID of the customer
     * @return The CustomerType enum
     * @throws RuntimeException if the customer is not found
     */
    @Transactional(readOnly = true)
    public CustomerType getCustomerType(UUID customerUUID) {
        log.info("Checking customer type for: {}", customerUUID);

        Customer customer = customerRepository.findCustomerByUuid(customerUUID)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + customerUUID));

        log.info("Customer {} is of type: {}", customerUUID, customer.getType());
        return customer.getType();
    }
}