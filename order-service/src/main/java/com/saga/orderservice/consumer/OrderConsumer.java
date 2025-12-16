package com.saga.orderservice.consumer;

import com.saga.common.dto.OrderStatusUpdateDTO;
import com.saga.common.enums.SagaFinalStatus;
import com.saga.common.topics.KafkaTopic;
import com.saga.orderservice.entity.Order;
import com.saga.orderservice.entity.enums.OrderStatus;
import com.saga.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderConsumer {

    private final OrderRepository orderRepository;

    /**
     * This listener is responsible for "closing the loop".
     * It listens for the final saga outcome from the orchestrator and updates
     * this service's local database.
     */
    @Transactional
    @KafkaListener(topics = KafkaTopic.ORDER_STATUS_UPDATE, groupId = "order-group")
    public void handleOrderStatusUpdate(OrderStatusUpdateDTO updateDTO) {
        log.info("Received final status update for order {}: {}", updateDTO.getOrderId(), updateDTO.getStatus());

        // Find the order in the local database
        Order order = orderRepository.findById(updateDTO.getOrderId())
                .orElse(null);

        if (order == null) {
            log.error("Order not found for status update: {}", updateDTO.getOrderId());
            // In a real system, you might send this to a dead-letter queue
            return;
        }

        // Translate the shared DTO status to the local entity status
        if (updateDTO.getStatus() == SagaFinalStatus.COMPLETED) {
            order.setStatus(OrderStatus.COMPLETED);
            log.info("Order {} status set to COMPLETED", order.getId());
        } else {
            order.setStatus(OrderStatus.CANCELLED);
            log.info("Order {} status set to CANCELLED", order.getId());
        }

        // Save the final status
        orderRepository.save(order);
    }
}