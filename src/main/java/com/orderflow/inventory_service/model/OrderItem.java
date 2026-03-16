package com.orderflow.inventory_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    private String productId; // Reference to the original product

    // --- SNAPSHOT FIELDS ---
    // If the Product name changes later, this order stays historically accurate.
    private String productName;

    // If the Product price changes later, this order stays historically accurate.
    private BigDecimal priceAtPurchase;
    // -----------------------

    private Integer quantity;
}
