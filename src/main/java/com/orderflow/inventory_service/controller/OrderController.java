package com.orderflow.inventory_service.controller;

import com.orderflow.inventory_service.dto.OrderRequest;
import com.orderflow.inventory_service.model.Order;
import com.orderflow.inventory_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // 1. Tells Spring this handles HTTP requests and returns JSON
@RequestMapping("/api/orders") // 2. Base URL for all methods in this class
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    // 3. @Valid checks the annotations in OrderRequest (@NotBlank, @Min)
    // If validation fails, it throws MethodArgumentNotValidException immediately.
    public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest request) {

        // We call the service. If it succeeds, we get an Order back.
        // If it fails (stock issues), the Service throws an RuntimeException.
        Order createdOrder = orderService.processOrder(request);

        // 4. Return HTTP 201 (Created) with the order data
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }


}
