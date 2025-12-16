package com.saga.provisioningservice.dto;

import lombok.Data;

/**
 * DTO for the external API request to define a new provisionable service.
 */
@Data
public class ServiceDefinitionDTO {
    private String serviceType; // e.g., "PREMIUM_SUPPORT"
    private String description;
}