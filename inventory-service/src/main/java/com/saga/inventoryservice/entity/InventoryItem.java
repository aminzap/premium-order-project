package com.saga.inventoryservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private UUID uuid;

    /**
     * The total physical stock of this item.
     */
    private int totalStock;

    /**
     * Stock that is "held" by pending sagas but not yet finalized/shipped.
     * Available stock is (totalStock - reservedStock).
     */
    private int reservedStock;
}