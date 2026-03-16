package com.orderflow.inventory_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "products") // 1. Tells Mongo this is a table/collection
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    private String id; // The internal Mongo ObjectId (e.g., 507f1f77...)

    @Indexed(unique = true) // 2. Prevents duplicate SKUs
    private String productId; // The Business ID (e.g., "SKU-001")

    private String productName;

    private BigDecimal price;

    private Integer stockQuantity; // Renamed for clarity (was 'quantity')

    @Version // 3. CRITICAL: Enables Optimistic Locking
    private Long version; // Use Long (safer than Integer for massive updates)
}
