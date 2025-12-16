package com.saga.paymentservice.controller;

import com.saga.paymentservice.dto.WalletRequestDTO;
import com.saga.paymentservice.entity.CustomerWallet;
import com.saga.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * API endpoint to create or update a customer's wallet and set their balance.
     * This replaces the dummy data initialization.
     *
     * @param request The request containing customerId and balance
     * @return The created or updated CustomerWallet entity
     */
    @PostMapping("/wallet")
    public ResponseEntity<CustomerWallet> createOrUpdateWallet(@RequestBody WalletRequestDTO request) {
        CustomerWallet wallet = paymentService.createOrUpdateWallet(request);
        return ResponseEntity.ok(wallet);
    }
}