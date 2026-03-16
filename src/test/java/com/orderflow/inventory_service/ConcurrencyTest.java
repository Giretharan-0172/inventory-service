package com.orderflow.inventory_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orderflow.inventory_service.dto.OrderRequest;
import com.orderflow.inventory_service.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
public class ConcurrencyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    public void testConcurrency_OrderPlacement() throws InterruptedException {
        int numberOfThreads = 20;
        String userId = "698849c49254e8cbc07b7f95"; // Example ID
        String productId = "PROD-1";

        User userDetails = new User(
                "admin@example.com",
                "admin123",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        String token = jwtUtil.generateToken(userDetails);

        CountDownLatch latch = new CountDownLatch(1);
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            executorService.submit(() -> {
                try {
                    OrderRequest request = new OrderRequest();
                    request.setUserId(userId);
                    List<OrderRequest.OrderItemRequest> items = new ArrayList<>();
                    OrderRequest.OrderItemRequest item = new OrderRequest.OrderItemRequest();
                    item.setProductId(productId);
                    item.setQuantity(1);
                    items.add(item);
                    request.setItems(items);

                    latch.await();

                    mockMvc.perform(post("/api/orders")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                            .andDo(result -> {
                                int status = result.getResponse().getStatus();
                                if (status == 200 || status == 201) {
                                    successCount.incrementAndGet();
                                } else {
                                    failCount.incrementAndGet();
                                }
                            });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        System.out.println("⚠️ STARTING CONCURRENCY TEST...");
        latch.countDown();
        Thread.sleep(3000);
        executorService.shutdown();

        System.out.println("\n--- CONCURRENCY TEST RESULTS ---");
        System.out.println("Total Requests: " + numberOfThreads);
        System.out.println("Successful Orders: " + successCount.get());
        System.out.println("Failed Orders (Conflict/Stock): " + failCount.get());
        System.out.println("--------------------------------\n");
    }
}
