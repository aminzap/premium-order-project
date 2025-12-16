package com.saga.paymentservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Data
public class CustomerWallet {

    @Id
    private UUID customer;

    private BigDecimal balance;
}