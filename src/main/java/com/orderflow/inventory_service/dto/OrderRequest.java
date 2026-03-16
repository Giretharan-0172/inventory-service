package com.orderflow.inventory_service.dto;


import jakarta.validation.constraints.Min; // From 'validation' dependency
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    // Who is buying? (In a real app, this comes from the JWT token, not the body)
    // But for now, we'll pass it in to keep it simple.
    private String userId;

    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotBlank(message = "Product ID is required")
        private String productId;

        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
    }
}
