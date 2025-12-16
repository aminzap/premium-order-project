package com.saga.inventoryservice.consumer;

import com.saga.common.dto.InventoryRequest;
import com.saga.common.dto.InventoryResultEvent;
import com.saga.common.dto.ReleaseRequest;
import com.saga.common.topics.KafkaTopic;
import com.saga.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryConsumer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final InventoryService inventoryService;

    /**
     * Listens for inventory reservation commands from the orchestrator.
     */
    @KafkaListener(topics = KafkaTopic.INVENTORY_COMMANDS, groupId = "inventory-group")
    public void handleReserveInventory(InventoryRequest request) {
        log.info("Received inventory reservation request for order: {}", request.getOrderId());

        InventoryResultEvent reply = new InventoryResultEvent();
        reply.setOrderId(request.getOrderId());

        try {
            // 1. Call the business logic
            inventoryService.reserveItems(request.getItem(), request.getQuantity());
            reply.setSuccess(true);

        } catch (Exception e) {
            // 2. If it fails, prepare a failure reply
            log.warn("Failed to reserve inventory for order: {}. Reason: {}", request.getOrderId(), e.getMessage());
            reply.setSuccess(false);
            reply.setFailureReason(e.getMessage());
        }

        // 3. Send the reply (success or fail) back to the orchestrator
        kafkaTemplate.send(KafkaTopic.INVENTORY_REPLY, reply);
        log.info("Sent inventory reply for order: {}", request.getOrderId());
    }

    /**
     * Listens for inventory compensation (release) commands from the orchestrator.
     */
    @KafkaListener(topics = KafkaTopic.INVENTORY_COMPENSATE, groupId = "inventory-group")
    public void handleReleaseInventory(ReleaseRequest request) {
        log.info("Received inventory compensation (release) request for order: {}", request.getOrderId());
        try {
            // Call the compensating business logic
            inventoryService.releaseItems(request.getItem(), request.getQuantity());
            log.info("Inventory released (compensated) for order: {}", request.getOrderId());

        } catch (Exception e) {
            // This follows the best practice: log the error, but do not throw it.
            // A failing compensation is a critical state requiring manual review.
            log.error(
                    "CRITICAL: FAILED TO COMPENSATE INVENTORY for order: {}. Manual fix needed. Reason: {}",
                    request.getOrderId(),
                    e.getMessage()
            );
        }
    }
}