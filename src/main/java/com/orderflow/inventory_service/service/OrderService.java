package com.orderflow.inventory_service.service;

import com.orderflow.inventory_service.dto.OrderRequest;
import com.orderflow.inventory_service.event.OrderPlacedEvent;
import com.orderflow.inventory_service.exception.InsufficientStockException;
import com.orderflow.inventory_service.model.Order;
import com.orderflow.inventory_service.model.OrderItem;
import com.orderflow.inventory_service.model.OrderStatus;
import com.orderflow.inventory_service.model.Product;
import com.orderflow.inventory_service.repository.OrderRepository;
import com.orderflow.inventory_service.repository.ProductRepository;
import com.orderflow.inventory_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.orderflow.inventory_service.config.RabbitMQConfig;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor // Injects the repositories automatically
public class OrderService {

    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;
    private final UserRepository userRepo;

    private final ApplicationEventPublisher eventPublisher;
    private final RabbitTemplate rabbitTemplate;

    @Transactional // The "All or Nothing" Switch
    @Retryable(retryFor = {
            OptimisticLockingFailureException.class }, maxAttempts = 5, backoff = @Backoff(delay = 100, multiplier = 2, maxDelay = 1000))
    public Order processOrder(OrderRequest OrderRequest) {

        userRepo.findById(OrderRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("Invalid User ID"));

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 1. Loop through requested items
        for (com.orderflow.inventory_service.dto.OrderRequest.OrderItemRequest itemRequest : OrderRequest.getItems()) {

            // A. Fetch Product (Or fail if not exists)
            Product product = productRepo.findByProductId(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product SKU not found: " + itemRequest.getProductId()));

            // B. Check Stock
            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getProductName());
            }

            // C. Deduct Stock
            product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());

            // D. Save Product
            // CRITICAL: This line triggers the Optimistic Locking check!
            // If version changed since we read it in Step A, Spring throws Exception here.
            productRepo.save(product);

            // E. Create Snapshot (OrderItem)
            // We copy the price NOW so future price changes don't affect history.
            OrderItem orderItem = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getProductName())
                    .priceAtPurchase(product.getPrice()) // SNAPSHOT!
                    .quantity(itemRequest.getQuantity())
                    .build();

            orderItems.add(orderItem);

            // Calculate total: price * quantity
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        // 2. Build the Order
        Order order = Order.builder()
                .userId(OrderRequest.getUserId())
                .items(orderItems)
                .totalAmount(totalAmount)
                .status(OrderStatus.CONFIRMED)
                .createdAt(Instant.now())
                .build();
        Order savedOrder = orderRepo.save(order);
        eventPublisher.publishEvent(new OrderPlacedEvent(this, savedOrder));
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, savedOrder);

        // 3. Save the Order
        return savedOrder;
    }
}
