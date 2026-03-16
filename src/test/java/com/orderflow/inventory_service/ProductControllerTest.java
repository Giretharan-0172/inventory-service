package com.orderflow.inventory_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orderflow.inventory_service.model.Product;
import com.orderflow.inventory_service.repository.ProductRepository;
import com.orderflow.inventory_service.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private String getAdminToken() {
        User userDetails = new User("admin@example.com", "admin123",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        return jwtUtil.generateToken(userDetails);
    }

    private String getCustomerToken() {
        User userDetails = new User("customer@example.com", "cust123",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        return jwtUtil.generateToken(userDetails);
    }

    @BeforeEach
    void setup() {
        productRepository.deleteAll();
    }

    @Test
    public void testGetAllProducts_RequiresAuth() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden()); // Without token

        mockMvc.perform(get("/api/products")
                .header("Authorization", "Bearer " + getCustomerToken()))
                .andExpect(status().isOk()); // With Customer token
    }

    @Test
    public void testCreateProduct_AdminOnly() throws Exception {
        Product prod = Product.builder()
                .productId("TEST-SKU-1")
                .productName("Test Item")
                .price(new BigDecimal("10.00"))
                .stockQuantity(100)
                .build();

        // Customer token should fail
        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + getCustomerToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(prod)))
                .andExpect(status().isForbidden());

        // Admin token should succeed
        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + getAdminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(prod)))
                .andExpect(status().isOk());
    }
}
