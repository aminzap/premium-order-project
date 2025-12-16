package com.saga.paymentservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for the external API request to create or update a wallet.
 */
@Data
public class WalletRequestDTO {
    private UUID customer;
    private BigDecimal balance;
}
