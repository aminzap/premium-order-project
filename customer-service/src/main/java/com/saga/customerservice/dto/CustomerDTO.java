package com.saga.customerservice.dto;

import com.saga.customerservice.enums.CustomerType;
import lombok.Data;

/**
 * DTO for the external API request to create or update a customer.
 */
@Data
public class CustomerDTO {
    private String name;
    private CustomerType type;
}