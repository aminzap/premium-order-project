package com.saga.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerReplyEvent {
    /**
     * A constant to represent a customer that could not be found.
     */
    private UUID orderId;
    private UUID customer;
    private boolean success;
    private String customerType; // "PREMIUM" or "REGULAR" (only if success is true)
    private String failureReason;
}
