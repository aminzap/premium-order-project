package com.saga.inventoryservice.dto;

import lombok.Data;

import java.util.UUID;

/**
 * DTO for the external API request to create or update an item's stock.
 */
@Data
public class StockItemDTO {
    private UUID item;
    private int totalStock;
}