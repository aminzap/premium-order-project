package com.saga.provisioningservice.entity;

import com.saga.provisioningservice.enums.ServiceType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class ServiceDefinition {

    @Id
    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;

    private String description;
}