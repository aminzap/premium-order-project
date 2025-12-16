package com.saga.paymentservice.service;

import com.saga.paymentservice.dto.WalletRequestDTO;
import com.saga.paymentservice.entity.CustomerWallet;
import com.saga.paymentservice.repository.CustomerWalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final CustomerWalletRepository walletRepository;

    /**
     * Creates a new wallet or updates an existing one for a customer.
     *
     * @param request The DTO containing customerId and initial balance
     * @return The saved CustomerWallet entity
     */
    @Transactional
    public CustomerWallet createOrUpdateWallet(WalletRequestDTO request) {
        CustomerWallet wallet = walletRepository.findById(request.getCustomer())
                .orElse(new CustomerWallet()); // Create new if not found

        wallet.setCustomer(request.getCustomer());
        wallet.setBalance(request.getBalance());

        log.info("Creating or updating wallet for customer: {}. New balance: {}",
                wallet.getCustomer(), wallet.getBalance());

        return walletRepository.save(wallet);
    }

    /**
     * Processes the payment for a given customer.
     * This is the main "action" step.
     *
     * @param customer The ID of the customer
     * @param amount     The amount to debit
     * @throws RuntimeException if the wallet is not found or funds are insufficient
     */
    @Transactional
    public void processPayment(UUID customer, BigDecimal amount) {
        log.info("Attempting to process payment for customer: {}, amount: {}", customer, amount);

        CustomerWallet wallet = walletRepository.findById(customer)
                .orElseThrow(() -> new RuntimeException("Wallet not found for customer: " + customer));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds for customer: " + customer);
        }

        // This is the main action: debit the wallet
        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);
        log.info("Payment successful for customer: {}. New balance: {}", customer, wallet.getBalance());
    }

    /**
     * Processes a refund for a given customer.
     * This is the "compensating transaction".
     *
     * @param customerId The ID of the customer
     * @param amount     The amount to credit (refund)
     */
    @Transactional
    public void refundPayment(UUID customerId, BigDecimal amount) {
        log.info("Attempting to refund payment for customer: {}, amount: {}", customerId, amount);

        CustomerWallet wallet = walletRepository.findById(customerId)
                .orElse(null); // Don't throw if not found, just log

        if (wallet == null) {
            log.error("CRITICAL: Wallet not found for refund: {}. Manual intervention required.", customerId);
            // In a real system, we might create the wallet or send to a dead-letter queue
            return;
        }

        // This is the compensating action: credit the wallet
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
        log.info("Refund successful for customer: {}. New balance: {}", customerId, wallet.getBalance());
    }
}