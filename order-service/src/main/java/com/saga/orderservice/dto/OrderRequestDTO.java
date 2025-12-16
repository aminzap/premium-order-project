package com.saga.orderservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class OrderRequestDTO {
    private UUID customer;
    private BigDecimal amount;
    private UUID item;
    private int quantity;
}
