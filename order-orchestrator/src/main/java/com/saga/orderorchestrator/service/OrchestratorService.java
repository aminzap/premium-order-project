package com.saga.orderorchestrator.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saga.common.dto.*;
import com.saga.common.enums.SagaFinalStatus;
import com.saga.common.topics.KafkaTopic;
import com.saga.orderorchestrator.entity.SagaState;
import com.saga.orderorchestrator.enums.SagaStatus;
import com.saga.orderorchestrator.repository.SagaStateRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrchestratorService {

    // Manually declared logger to avoid IDE/Lombok issues
    private static final Logger log = LoggerFactory.getLogger(OrchestratorService.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final SagaStateRepository sagaStateRepository;
    private final ObjectMapper objectMapper;

    /**
     * 1. START THE SAGA
     * Listens for the initial order creation event.
     */
    @Transactional
    @KafkaListener(topics = KafkaTopic.ORDER_CREATED, groupId = "orchestrator-group")
    public void handleOrderCreated(SagaRequest request) {
        log.info("Starting Saga for Order ID: {}", request.getOrderId());

        try {
            SagaState state = new SagaState();
            state.setOrderId(request.getOrderId());
            state.setCurrentState(SagaStatus.CHECKING_CUSTOMER);
            // Store the original request as JSON for later use in compensation
            state.setInitialSagaRequest(objectMapper.writeValueAsString(request));
            sagaStateRepository.save(state);

            // Send first command
            kafkaTemplate.send(KafkaTopic.CUSTOMER_COMMANDS, request);

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize SagaRequest for Order ID: {}", request.getOrderId(), e);
        } catch (Exception e) {
            log.error("Failed to start saga for Order ID: {}", request.getOrderId(), e);
        }
    }

    /**
     * 2. RECEIVE CUSTOMER REPLY
     * Handles reply from customer-service.
     */
    @Transactional
    @KafkaListener(topics = KafkaTopic.CUSTOMER_REPLY, groupId = "orchestrator-group")
    public void handleCustomerReply(CustomerReplyEvent reply) {
        SagaState state = sagaStateRepository.findById(reply.getOrderId()).orElse(null);
        if (state == null || state.getCurrentState() != SagaStatus.CHECKING_CUSTOMER) {
            log.warn("Received customer reply for already processed or unknown saga: {}", reply.getOrderId());
            return;
        }

        SagaRequest originalRequest = getOriginalRequest(state);

        if (reply.isSuccess()) {
            // --- SUCCESS FLOW ---
            state.setCustomerType(reply.getCustomerType());
            String customerType = reply.getCustomerType();

            if ("PREMIUM".equals(customerType)) {
                // PREMIUM FLOW: Start payment and inventory in parallel
                log.info("Order {}: Customer is PREMIUM. Starting parallel execution.", state.getOrderId());
                state.setCurrentState(SagaStatus.AWAITING_PARALLEL_REPLIES);

                BigDecimal discountedAmount = originalRequest.getAmount().multiply(new BigDecimal("0.90"));
                kafkaTemplate.send(KafkaTopic.PAYMENT_COMMANDS, createPaymentRequest(originalRequest, discountedAmount));
                kafkaTemplate.send(KafkaTopic.INVENTORY_COMMANDS, createInventoryRequest(originalRequest));

            } else {
                // REGULAR FLOW: Start payment sequentially
                log.info("Order {}: Customer is REGULAR. Starting sequential execution.", state.getOrderId());
                state.setCurrentState(SagaStatus.AWAITING_PAYMENT);
                kafkaTemplate.send(KafkaTopic.PAYMENT_COMMANDS, createPaymentRequest(originalRequest, originalRequest.getAmount()));
            }

        } else {
            // --- FAILURE FLOW ---
            log.error("Order {}: Saga FAILED. Reason: {}", state.getOrderId(), reply.getFailureReason());
            // This is the first step, so no compensation is needed.
            state.setCurrentState(SagaStatus.FAILED);
            sendOrderFinalStatusUpdate(state.getOrderId(), SagaFinalStatus.CANCELLED);
        }

        sagaStateRepository.save(state);
    }

    /**
     * 3. RECEIVE PAYMENT REPLY
     * Handles reply from payment-service.
     */
    @Transactional
    @KafkaListener(topics = KafkaTopic.PAYMENT_REPLY, groupId = "orchestrator-group")
    public void handlePaymentReply(PaymentResultEvent reply) {
        SagaState state = sagaStateRepository.findById(reply.getOrderId()).orElse(null);
        if (state == null || state.isPaymentComplete()) {
            log.warn("Received duplicate or unknown payment reply for saga: {}", reply.getOrderId());
            return; // Idempotency check
        }

        if (reply.isSuccess()) {
            log.info("Order {}: Payment SUCCESSFUL.", state.getOrderId());
            state.setPaymentComplete(true);

            if (state.getCurrentState() == SagaStatus.AWAITING_PARALLEL_REPLIES) {
                // Parallel flow: Check if inventory is also done
                if (state.isInventoryComplete()) {
                    proceedToProvisioning(state);
                }
            } else if (state.getCurrentState() == SagaStatus.AWAITING_PAYMENT) {
                // Sequential (Regular) flow: Proceed to inventory
                state.setCurrentState(SagaStatus.AWAITING_INVENTORY);
                kafkaTemplate.send(KafkaTopic.INVENTORY_COMMANDS, createInventoryRequest(getOriginalRequest(state)));
            }
        } else {
            // Payment Failed: Trigger rollback
            log.error("Order {}: Payment FAILED. Reason: {}", state.getOrderId(), reply.getFailureReason());
            triggerRollback(state, "PAYMENT_FAILED: " + reply.getFailureReason());
        }
        sagaStateRepository.save(state);
    }

    /**
     * 4. RECEIVE INVENTORY REPLY
     * Handles reply from inventory-service.
     */
    @Transactional
    @KafkaListener(topics = KafkaTopic.INVENTORY_REPLY, groupId = "orchestrator-group")
    public void handleInventoryReply(InventoryResultEvent reply) {
        SagaState state = sagaStateRepository.findById(reply.getOrderId()).orElse(null);
        if (state == null || state.isInventoryComplete()) {
            log.warn("Received duplicate or unknown inventory reply for saga: {}", reply.getOrderId());
            return; // Idempotency
        }

        if (reply.isSuccess()) {
            log.info("Order {}: Inventory SUCCESSFUL.", state.getOrderId());
            state.setInventoryComplete(true);

            if (state.getCurrentState() == SagaStatus.AWAITING_PARALLEL_REPLIES) {
                // Parallel flow: Check if payment is also done
                if (state.isPaymentComplete()) {
                    proceedToProvisioning(state);
                }
            } else if (state.getCurrentState() == SagaStatus.AWAITING_INVENTORY) {
                // Sequential (Regular) flow: Saga is complete.
                log.info("Order {}: Saga COMPLETED (Regular Customer).", state.getOrderId());
                state.setCurrentState(SagaStatus.COMPLETED);
                sendOrderFinalStatusUpdate(state.getOrderId(), SagaFinalStatus.COMPLETED);
            }
        } else {
            // Inventory Failed: Trigger rollback
            log.error("Order {}: Inventory FAILED. Reason: {}", state.getOrderId(), reply.getFailureReason());
            triggerRollback(state, "INVENTORY_FAILED: " + reply.getFailureReason());
        }
        sagaStateRepository.save(state);
    }

    /**
     * 5. RECEIVE PROVISIONING REPLY
     * Handles reply from provisioning-service (Premium customers only).
     */
    @Transactional
    @KafkaListener(topics = KafkaTopic.PROVISIONING_REPLY, groupId = "orchestrator-group")
    public void handleProvisioningReply(ProvisioningResultEvent reply) {
        SagaState state = sagaStateRepository.findById(reply.getOrderId()).orElse(null);
        if (state == null || state.getCurrentState() != SagaStatus.AWAITING_PROVISIONING) {
            log.warn("Received out-of-order provisioning reply for saga: {}", reply.getOrderId());
            return;
        }

        if (reply.isSuccess()) {
            // Saga is fully complete for Premium customer.
            log.info("Order {}: Provisioning SUCCESSFUL. Saga COMPLETED (Premium Customer).", state.getOrderId());
            state.setProvisioningComplete(true);
            state.setCurrentState(SagaStatus.COMPLETED);
            sendOrderFinalStatusUpdate(state.getOrderId(), SagaFinalStatus.COMPLETED);
        } else {
            // Provisioning Failed: Trigger rollback
            log.error("Order {}: Provisioning FAILED. Reason: {}", state.getOrderId(), reply.getFailureReason());
            triggerRollback(state, "PROVISIONING_FAILED: " + reply.getFailureReason());
        }
        sagaStateRepository.save(state);
    }


    // --- HELPER & ROLLBACK METHODS ---

    /**
     * Helper to move to the provisioning step (Premium only).
     */
    private void proceedToProvisioning(SagaState state) {
        log.info("Order {}: Payment and Inventory complete. Proceeding to Provisioning.", state.getOrderId());
        state.setCurrentState(SagaStatus.AWAITING_PROVISIONING);
        kafkaTemplate.send(KafkaTopic.PROVISIONING_COMMANDS, createProvisioningRequest(getOriginalRequest(state)));
        sagaStateRepository.save(state); // Save state change
    }

    /**
     * This is the master rollback method.
     * It checks what has been completed and sends compensation commands.
     */
    private void triggerRollback(SagaState state, String reason) {
        // Idempotency check: Don't roll back twice
        if (state.getCurrentState() == SagaStatus.ROLLING_BACK || state.getCurrentState() == SagaStatus.FAILED) {
            return;
        }

        log.error("Order {}: Saga FAILED: {}. Starting compensating transactions.", state.getOrderId(), reason);
        state.setCurrentState(SagaStatus.ROLLING_BACK);

        // 1. Send final "CANCELLED" status to order-service
        sendOrderFinalStatusUpdate(state.getOrderId(), SagaFinalStatus.CANCELLED);

        // 2. Send compensation commands for steps that succeeded
        SagaRequest originalRequest = getOriginalRequest(state);

        if (state.isProvisioningComplete()) {
            log.info("Order {}: Sending compensation to Provisioning service.", state.getOrderId());
            kafkaTemplate.send(KafkaTopic.PROVISIONING_COMPENSATE, createDeprovisionRequest(originalRequest));
        }
        if (state.isInventoryComplete()) {
            log.info("Order {}: Sending compensation to Inventory service.", state.getOrderId());
            kafkaTemplate.send(KafkaTopic.INVENTORY_COMPENSATE, createReleaseRequest(originalRequest));
        }
        if (state.isPaymentComplete()) {
            log.info("Order {}: Sending compensation to Payment service (Refund).", state.getOrderId());
            // We must find the *actual* amount paid (in case of discount)
            BigDecimal amountPaid = "PREMIUM".equals(state.getCustomerType()) ?
                    originalRequest.getAmount().multiply(new BigDecimal("0.90")) :
                    originalRequest.getAmount();
            kafkaTemplate.send(KafkaTopic.PAYMENT_COMPENSATE, createRefundRequest(originalRequest, amountPaid));
        }

        state.setCurrentState(SagaStatus.FAILED);
        sagaStateRepository.save(state);
    }

    /**
     * Sends the final saga outcome back to the order-service to close the loop.
     */
    private void sendOrderFinalStatusUpdate(UUID orderId, SagaFinalStatus status) {
        OrderStatusUpdateDTO updateDTO = new OrderStatusUpdateDTO(orderId, status);
        kafkaTemplate.send(KafkaTopic.ORDER_STATUS_UPDATE, updateDTO);
        log.info("Sent final status update for order {}: {}", orderId, status);
    }

    // --- DTO Creation Helpers ---

    private SagaRequest getOriginalRequest(SagaState state) {
        try {
            return objectMapper.readValue(state.getInitialSagaRequest(), SagaRequest.class);
        } catch (JsonProcessingException e) {
            log.error("CRITICAL: Could not parse original saga request for Order ID: {}", state.getOrderId(), e);
            // This is a fatal error, re-throw to stop processing
            throw new RuntimeException("Failed to parse original request", e);
        }
    }

    private PaymentRequest createPaymentRequest(SagaRequest r, BigDecimal amount) {
        return new PaymentRequest(r.getOrderId(), r.getCustomer(), amount);
    }

    private InventoryRequest createInventoryRequest(SagaRequest r) {
        return new InventoryRequest(r.getOrderId(), r.getItem(), r.getQuantity());
    }

    private ProvisioningRequest createProvisioningRequest(SagaRequest r) {
        // In a real app, this might be more complex
        String serviceType = "PREMIUM_SUPPORT";
        return new ProvisioningRequest(r.getOrderId(), r.getCustomer(), serviceType);
    }

    private RefundRequest createRefundRequest(SagaRequest r, BigDecimal amount) {
        return new RefundRequest(r.getOrderId(), r.getCustomer(), amount);
    }

    private ReleaseRequest createReleaseRequest(SagaRequest r) {
        return new ReleaseRequest(r.getOrderId(), r.getItem(), r.getQuantity());
    }

    private DeprovisionRequest createDeprovisionRequest(SagaRequest r) {
        String serviceType = "PREMIUM_SUPPORT"; // Must match the one that was provisioned
        return new DeprovisionRequest(r.getOrderId(), r.getCustomer(), serviceType);
    }
}