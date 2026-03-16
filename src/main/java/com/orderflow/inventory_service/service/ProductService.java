package com.orderflow.inventory_service.service;

import com.orderflow.inventory_service.model.Product;
import com.orderflow.inventory_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Product getProductById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product createProduct(Product product) {
        if (productRepository.findByProductId(product.getProductId()).isPresent()) {
            throw new RuntimeException("Product ID already exists");
        }
        return productRepository.save(product);
    }

    public Product updateProduct(String id, Product productRequest) {
        Product existing = getProductById(id);
        existing.setProductName(productRequest.getProductName());
        existing.setPrice(productRequest.getPrice());
        existing.setStockQuantity(productRequest.getStockQuantity());
        // Do not update the version field manually
        return productRepository.save(existing);
    }

    public void deleteProduct(String id) {
        Product existing = getProductById(id);
        productRepository.delete(existing);
    }
}
