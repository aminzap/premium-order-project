package com.saga.inventoryservice.service;

import com.saga.inventoryservice.dto.StockItemDTO;
import com.saga.inventoryservice.entity.InventoryItem;
import com.saga.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    /**
     * Creates a new item or updates its total stock level.
     * This is called by the new REST API.
     *
     * @param dto The DTO containing itemId and total stock
     * @return The saved InventoryItem entity
     */
    @Transactional
    public InventoryItem createOrUpdateItem(StockItemDTO dto) {
        InventoryItem item = inventoryRepository.findByUuid(dto.getItem())
                .orElse(new InventoryItem()); // Create new if not found

        item.setUuid(UUID.randomUUID());
        item.setTotalStock(dto.getTotalStock());
        if (item.getId() == null) {
            item.setReservedStock(0); // Ensure reserved is initialized
        }

        log.info("Creating or updating inventory for item: {}. New total stock: {}",
                item.getUuid(), item.getTotalStock());

        return inventoryRepository.save(item);
    }

    /**
     * Reserves stock for a given item.
     * This is the main "action" step.
     *
     * @param itemId   The ID of the item
     * @param quantity The quantity to reserve
     * @throws RuntimeException if the item is not found or stock is insufficient
     */
    @Transactional
    public void reserveItems(UUID itemId, int quantity) {
        log.info("Attempting to reserve {} of item: {}", quantity, itemId);

        InventoryItem item = inventoryRepository.findByUuid(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found: " + itemId));

        // Best practice: calculate available stock
        int availableStock = item.getTotalStock() - item.getReservedStock();

        if (availableStock < quantity) {
            throw new RuntimeException("Insufficient stock for item: " + itemId + ". Available: " + availableStock);
        }

        // This is the main action: increment reserved stock
        item.setReservedStock(item.getReservedStock() + quantity);
        inventoryRepository.save(item);
        log.info("Stock reserved for item: {}. New reserved stock: {}", itemId, item.getReservedStock());
    }

    /**
     * Releases reserved stock for a given item.
     * This is the "compensating transaction".
     *
     * @param itemId   The ID of the item
     * @param quantity The quantity to release
     */
    @Transactional
    public void releaseItems(UUID itemId, int quantity) {
        log.info("Attempting to release (compensate) {} of item: {}", quantity, itemId);

        InventoryItem item = inventoryRepository.findByUuid(itemId)
                .orElse(null); // Do not throw if not found

        if (item == null) {
            // This is an inconsistent state, but we MUST NOT throw an exception.
            // Log it for manual review.
            log.error("CRITICAL: Item not found for stock release (compensation): {}. Manual intervention required.", itemId);
            return;
        }

        // This is the compensating action: decrement reserved stock
        // Use Math.max to prevent reserved stock from ever going below zero.
        item.setReservedStock(Math.max(0, item.getReservedStock() - quantity));
        inventoryRepository.save(item);
        log.info("Stock released for item: {}. New reserved stock: {}", itemId, item.getReservedStock());
    }
}
