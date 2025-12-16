package com.saga.provisioningservice.consumer;

import com.saga.common.dto.DeprovisionRequest;
import com.saga.common.dto.ProvisioningRequest;
import com.saga.common.dto.ProvisioningResultEvent;
import com.saga.common.topics.KafkaTopic;
import com.saga.provisioningservice.enums.ServiceType;
import com.saga.provisioningservice.service.ProvisioningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProvisioningConsumer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ProvisioningService provisioningService;

    /**
     * Listens for service provisioning commands from the orchestrator.
     */
    @KafkaListener(topics = KafkaTopic.PROVISIONING_COMMANDS, groupId = "provisioning-group")
    public void handleProvisioning(ProvisioningRequest request) {
        log.info("Received provisioning request for order: {}", request.getOrderId());

        ProvisioningResultEvent reply = new ProvisioningResultEvent();
        reply.setOrderId(request.getOrderId());

        try {
            // 1. Anti-Corruption: Convert String from DTO to internal enum
            ServiceType serviceType = ServiceType.fromString(request.getServiceType());

            // 2. Call the business logic with the type-safe enum
            provisioningService.activateService(request.getCustomer(), serviceType);
            reply.setSuccess(true);

        } catch (Exception e) {
            // 3. This will catch both "IllegalArgumentException" and business logic errors
            log.warn("Failed to provision service for order: {}. Reason: {}", request.getOrderId(), e.getMessage());
            reply.setSuccess(false);
            reply.setFailureReason(e.getMessage());
        }

        // 4. Send the reply
        kafkaTemplate.send(KafkaTopic.PROVISIONING_REPLY, reply);
        log.info("Sent provisioning reply for order: {}", request.getOrderId());
    }

    /**
     * Listens for service de-provisioning (compensation) commands.
     */
    @KafkaListener(topics = KafkaTopic.PROVISIONING_COMPENSATE, groupId = "provisioning-group")
    public void handleDeProvisioning(DeprovisionRequest request) {
        log.info("Received de-provisioning (compensation) request for order: {}", request.getOrderId());
        try {
            // 1. Anti-Corruption: Convert String from DTO to internal enum
            ServiceType serviceType = ServiceType.fromString(request.getServiceType());

            // 2. Call the compensating business logic
            provisioningService.deactivateService(request.getCustomer(), serviceType);
            log.info("Service de-provisioned (compensated) for order: {}", request.getOrderId());

        } catch (Exception e) {
            // 3. Best practice: Log, but do not throw.
            log.error(
                    "CRITICAL: FAILED TO COMPENSATE PROVISIONING for order: {}. Manual fix needed. Reason: {}",
                    request.getOrderId(),
                    e.getMessage()
            );
        }
    }
}