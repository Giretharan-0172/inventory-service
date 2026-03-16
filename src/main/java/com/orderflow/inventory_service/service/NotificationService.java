package com.orderflow.inventory_service.service;

import com.orderflow.inventory_service.config.RabbitMQConfig;
import com.orderflow.inventory_service.model.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void sendRabbitOrderConfirmation(Order order) {
        try {
            log.info("🐰 STARTING email generation for Order ID via RabbitMQ: {}", order.getId());
            Thread.sleep(5000); // Sleep for 5 seconds
            log.info("✅ EMAIL SENT via RabbitMQ to User: {}", order.getUserId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
