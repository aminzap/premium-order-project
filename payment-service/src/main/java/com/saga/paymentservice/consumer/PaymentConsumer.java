package com.saga.paymentservice.consumer;

import com.saga.common.dto.PaymentRequest;
import com.saga.common.dto.PaymentResultEvent;
import com.saga.common.dto.RefundRequest;
import com.saga.common.topics.KafkaTopic;
import com.saga.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentConsumer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PaymentService paymentService;

    /**
     * Listens for payment processing commands from the orchestrator.
     */
    @KafkaListener(topics = KafkaTopic.PAYMENT_COMMANDS, groupId = "payment-group")
    public void handleProcessPayment(PaymentRequest request) {
        log.info("Received payment processing request for order: {}", request.getOrderId());

        PaymentResultEvent reply = new PaymentResultEvent();
        reply.setOrderId(request.getOrderId());

        try {
            // 1. Call the business logic
            paymentService.processPayment(request.getCustomer(), request.getAmount());
            reply.setSuccess(true);

        } catch (Exception e) {
            // 2. If it fails, prepare a failure reply
            log.warn("Failed to process payment for order: {}. Reason: {}", request.getOrderId(), e.getMessage());
            reply.setSuccess(false);
            reply.setFailureReason(e.getMessage());
        }

        // 3. Send the reply (success or fail) back to the orchestrator
        kafkaTemplate.send(KafkaTopic.PAYMENT_REPLY, reply);
        log.info("Sent payment reply for order: {}", request.getOrderId());
    }

    /**
     * Listens for payment compensation (refund) commands from the orchestrator.
     */
    @KafkaListener(topics = KafkaTopic.PAYMENT_COMPENSATE, groupId = "payment-group")
    public void handleRefundPayment(RefundRequest request) {
        log.info("Received payment compensation (refund) request for order: {}", request.getOrderId());
        try {
            // Call the compensating business logic
            paymentService.refundPayment(request.getCustomer(), request.getAmount());
            log.info("Payment refunded (compensated) for order: {}", request.getOrderId());

        } catch (Exception e) {
            // A compensation *must not* fail.
            // If it does, it requires manual intervention.
            log.error(
                    "CRITICAL: FAILED TO COMPENSATE PAYMENT for order: {}. Manual fix needed. Reason: {}",
                    request.getOrderId(),
                    e.getMessage()
            );
        }
    }
}