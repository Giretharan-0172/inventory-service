package com.orderflow.inventory_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Document(collection = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    private String id; // The ObjectId we discussed

    private String userId; // In a real app, this comes from the JWT Token

    // --- THE SNAPSHOT PATTERN ---
    // We do NOT just store a list of product IDs.
    // We store the full item details (Price + Name) inside the Order.
    private List<OrderItem> items;
    // ----------------------------

    private BigDecimal totalAmount;

    private OrderStatus status; // Enum: PENDING, CONFIRMED, FAILED

    @CreatedDate // Automatically sets the time when saved
    private Instant createdAt;
}
