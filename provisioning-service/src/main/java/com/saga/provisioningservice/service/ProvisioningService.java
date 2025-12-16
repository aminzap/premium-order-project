package com.saga.provisioningservice.service;

import com.saga.provisioningservice.dto.ServiceDefinitionDTO;
import com.saga.provisioningservice.entity.CustomerService;
import com.saga.provisioningservice.entity.ServiceDefinition;
import com.saga.provisioningservice.enums.ServiceType;
import com.saga.provisioningservice.repository.CustomerServiceRepository;
import com.saga.provisioningservice.repository.ServiceDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProvisioningService {

    private final CustomerServiceRepository customerServiceRepo;
    private final ServiceDefinitionRepository definitionRepo;

    /**
     * Creates a new, provisionable service definition via the API.
     */
    @Transactional
    public ServiceDefinition createServiceDefinition(ServiceDefinitionDTO dto) {
        ServiceDefinition definition = new ServiceDefinition();

        // Convert String from API DTO to internal enum
        ServiceType type = ServiceType.fromString(dto.getServiceType());

        definition.setServiceType(type);
        definition.setDescription(dto.getDescription());

        log.info("Creating service definition: {}", type);
        return definitionRepo.save(definition);
    }

    /**
     * Activates a digital service for a customer.
     * This is the main "action" step.
     */
    @Transactional
    public void activateService(UUID customerId, ServiceType serviceType) {
        log.info("Attempting to provision service {} for customer {}", serviceType, customerId);

        // 1. Check if the service type is valid
        if (!definitionRepo.existsById(serviceType)) {
            throw new RuntimeException("Service type is not defined: " + serviceType);
        }

        // 2. Check if service is already active (idempotency)
        if (customerServiceRepo.findByCustomerAndServiceTypeAndActive(customerId, serviceType, true).isPresent()) {
            log.warn("Service {} already active for customer {}. Skipping.", serviceType, customerId);
            return; // Already done, just return successfully
        }

        // 3. Create or re-activate the service
        CustomerService service = customerServiceRepo.findByCustomerAndServiceType(customerId, serviceType)
                .orElse(new CustomerService());

        service.setCustomer(customerId);
        service.setServiceType(serviceType);
        service.setActive(true);

        customerServiceRepo.save(service);
        log.info("Successfully provisioned service {} for customer {}", serviceType, customerId);
    }

    /**
     * Deactivates a digital service for a customer.
     * This is the "compensating transaction".
     */
    @Transactional
    public void deactivateService(UUID customer, ServiceType serviceType) {
        log.info("Attempting to de-provision (compensate) service {} for customer {}", serviceType, customer);

        // Find the active service
        CustomerService service = customerServiceRepo.findByCustomerAndServiceTypeAndActive(customer, serviceType, true)
                .orElse(null); // Do not throw if not found

        if (service == null) {
            // Best practice: Log, but do not throw an exception from a compensation.
            log.warn("CRITICAL: Active service {} not found for de-provisioning customer {}. Manual review may be needed.",
                    serviceType, customer);
            return;
        }

        // This is the compensating action: mark as inactive
        service.setActive(false);
        customerServiceRepo.save(service);
        log.info("Successfully de-provisioned service {} for customer {}", serviceType, customer);
    }
}