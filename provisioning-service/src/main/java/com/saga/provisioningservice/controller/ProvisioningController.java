package com.saga.provisioningservice.controller;

import com.saga.provisioningservice.dto.ServiceDefinitionDTO;
import com.saga.provisioningservice.entity.ServiceDefinition;
import com.saga.provisioningservice.service.ProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/provisioning")
@RequiredArgsConstructor
public class ProvisioningController {

    private final ProvisioningService provisioningService;

    /**
     * API endpoint to define a new service that can be provisioned.
     *
     * @param dto The request containing serviceType (as a String) and description
     * @return The created ServiceDefinition entity
     */
    @PostMapping("/definitions")
    public ResponseEntity<?> createServiceDefinition(@RequestBody ServiceDefinitionDTO dto) {
        try {
            ServiceDefinition definition = provisioningService.createServiceDefinition(dto);
            return ResponseEntity.ok(definition);
        } catch (IllegalArgumentException e) {
            // Handle the case where the String is not a valid enum
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}