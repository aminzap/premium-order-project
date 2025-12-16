package com.saga.provisioningservice.enums;

import java.util.Arrays;

/**
 * Internal enum for strong type-safety within the service.
 */
public enum ServiceType {
    PREMIUM_SUPPORT,
    STANDARD_WARRANTY;

    /**
     * A helper method to safely convert a String to the enum.
     * This is our validation/conversion layer.
     *
     * @param text The incoming string from a DTO
     * @return The matching com.saga.provisioningservice.enums.ServiceType
     * @throws IllegalArgumentException if no match is found
     */
    public static ServiceType fromString(String text) {
        return Arrays.stream(values())
                .filter(st -> st.name().equalsIgnoreCase(text))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown or unsupported service type: " + text));
    }
}