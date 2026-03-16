package com.orderflow.inventory_service.config;

import com.orderflow.inventory_service.model.Product;
import com.orderflow.inventory_service.model.User;
import com.orderflow.inventory_service.repository.ProductRepository;
import com.orderflow.inventory_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.orderflow.inventory_service.model.Role;
import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 1. Create a Test User if none exists
        if (userRepo.count() == 0) {
            User user = User.builder()
                    .name("Test Admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepo.save(user);
            System.out.println(" Data Seeding: Created User ID: " + user.getId());
        }

        // 2. Create a Test Product if none exists
        if (productRepo.count() == 0) {
            Product product = Product.builder()
                    .productId("PROD-1") // The SKU we will query
                    .productName("iPhone 15")
                    .price(new BigDecimal("999.99"))
                    .stockQuantity(10) // Start with 10 items
                    .build();
            productRepo.save(product);
            System.out.println(" Data Seeding: Created Product ID: " + product.getId());
        }
    }
}
