package com.saga.customerservice.controller;

import com.saga.customerservice.dto.CustomerDTO;
import com.saga.customerservice.entity.Customer;
import com.saga.customerservice.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    /**
     * API endpoint to create a new customer.
     *
     * @param dto The request containing customerId, name, and type
     * @return The created Customer entity
     */
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody CustomerDTO dto) {
        Customer customer = customerService.createCustomer(dto);
        return ResponseEntity.ok(customer);
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }
}