package com.saga.orderservice.service;

import com.saga.common.dto.SagaRequest;
import com.saga.common.topics.KafkaTopic;
import com.saga.orderservice.dto.OrderRequestDTO;
import com.saga.orderservice.entity.Order;
import com.saga.orderservice.entity.enums.OrderStatus;
import com.saga.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public Order createOrder(OrderRequestDTO requestDTO) {
        // 1. Create and save the order in our local DB
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomer(requestDTO.getCustomer());
        order.setItem(requestDTO.getItem());
        order.setQuantity(requestDTO.getQuantity());
        order.setAmount(requestDTO.getAmount());
        order.setStatus(OrderStatus.PENDING); // Set initial status

        orderRepository.save(order);
        log.info("Order created locally with ID: {}", order.getId());

        // 2. Create the internal SagaRequest DTO from the common-library
        SagaRequest sagaRequest = new SagaRequest(
                order.getId(),
                order.getCustomer(),
                order.getAmount(),
                order.getItem(),
                order.getQuantity()
        );

        // 3. Publish the event to Kafka to start the saga
        kafkaTemplate.send(KafkaTopic.ORDER_CREATED, sagaRequest);
        log.info("Saga initiated, published to topic {}: {}", KafkaTopic.ORDER_CREATED, sagaRequest);

        return order;
    }
}