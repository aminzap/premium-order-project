package com.saga.provisioningservice.entity;

import com.saga.provisioningservice.enums.ServiceType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class CustomerService {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID customer;

    @Enumerated(EnumType.STRING)
    private ServiceType serviceType; // Uses the enum

    private boolean active;
}