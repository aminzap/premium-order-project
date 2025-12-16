package com.saga.orderservice.controller;

import com.saga.orderservice.dto.OrderRequestDTO;
import com.saga.orderservice.entity.Order;
import com.saga.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequestDTO requestDTO) {
        Order createdOrder = orderService.createOrder(requestDTO);
        return ResponseEntity.ok(createdOrder);
    }
}
