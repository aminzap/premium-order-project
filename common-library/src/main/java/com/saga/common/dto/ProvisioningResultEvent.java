package com.saga.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProvisioningResultEvent {
    private UUID orderId;
    private boolean success;
    private String failureReason;
}