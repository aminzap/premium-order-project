package com.saga.orderorchestrator.enums;

/**
 * Type-safe enum for all possible states of the saga.
 */
public enum SagaStatus {
    CHECKING_CUSTOMER,
    AWAITING_PAYMENT,
    AWAITING_INVENTORY,
    AWAITING_PARALLEL_REPLIES,
    AWAITING_PROVISIONING,
    ROLLING_BACK,
    COMPLETED,
    FAILED
}
