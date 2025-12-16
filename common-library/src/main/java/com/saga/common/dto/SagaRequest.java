package com.saga.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaRequest {
    private UUID orderId;
    private UUID customer;
    private BigDecimal amount;
    private UUID item;
    private int quantity;
}
