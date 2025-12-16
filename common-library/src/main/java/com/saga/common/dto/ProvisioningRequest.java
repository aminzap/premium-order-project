package com.saga.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProvisioningRequest {
    private UUID orderId;
    private UUID customer;
    private String serviceType; // e.g., "PREMIUM_SUPPORT"
}