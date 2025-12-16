package com.saga.orderorchestrator.entity;

import com.saga.orderorchestrator.enums.SagaStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class SagaState {

    @Id
    private UUID orderId;

    /**
     * Tracks the current step of the saga using our type-safe enum.
     */
    @Enumerated(EnumType.STRING)
    private SagaStatus currentState;

    /**
     * Flags to track completion of parallel steps.
     */
    private boolean paymentComplete;
    private boolean inventoryComplete;
    private boolean provisioningComplete;

    /**
     * Data collected during the saga.
     */
    private String customerType;

    /**
     * Stores the original order request as a JSON string.
     * This is crucial for rollbacks, as it contains all the data
     * (e.g., amount, itemId, quantity) needed for compensation.
     */
    @Lob
    private String initialSagaRequest;
}
