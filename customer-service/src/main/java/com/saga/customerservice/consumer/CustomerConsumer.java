package com.saga.customerservice.consumer;

import com.saga.common.dto.CustomerReplyEvent;
import com.saga.common.dto.SagaRequest;
import com.saga.common.topics.KafkaTopic;
import com.saga.customerservice.enums.CustomerType;
import com.saga.customerservice.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerConsumer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CustomerService customerService;

    @KafkaListener(topics = KafkaTopic.CUSTOMER_COMMANDS, groupId = "customer-group")
    public void handleCustomerCheck(SagaRequest request) {
        log.info("Received customer check request for order: {}", request.getOrderId());

        CustomerReplyEvent reply = new CustomerReplyEvent();
        reply.setOrderId(request.getOrderId());
        reply.setCustomer(request.getCustomer());

        try {
            // 1. Call the business logic
            CustomerType type = customerService.getCustomerType(request.getCustomer());

            // --- SUCCESS ---
            reply.setSuccess(true);
            reply.setCustomerType(type.name());

        } catch (Exception e) {
            // --- FAILURE ---
            log.warn("Customer check failed for order: {}. Reason: {}", request.getOrderId(), e.getMessage());
            reply.setSuccess(false);
            reply.setFailureReason(e.getMessage());
        }

        // 3. Send the reply back to the orchestrator
        kafkaTemplate.send(KafkaTopic.CUSTOMER_REPLY, reply);
        log.info("Sent customer reply for order: {}", request.getOrderId());
    }
}