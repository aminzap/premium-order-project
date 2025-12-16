package com.saga.inventoryservice.controller;

import com.saga.inventoryservice.dto.StockItemDTO;
import com.saga.inventoryservice.entity.InventoryItem;
import com.saga.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * API endpoint to create or update an item's total stock.
     * This replaces the dummy data initialization.
     *
     * @param dto The request containing itemId and totalStock
     * @return The created or updated InventoryItem entity
     */
    @PostMapping("/stock")
    public ResponseEntity<InventoryItem> createOrUpdateStock(@RequestBody StockItemDTO dto) {
        InventoryItem item = inventoryService.createOrUpdateItem(dto);
        return ResponseEntity.ok(item);
    }
}