package com.orderflow.inventory_service.repository;

import com.orderflow.inventory_service.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    // Spring Data magically implements this!
    // Equivalent to: db.products.findOne({ "sku": ?0 })
    Optional<Product> findByProductId(String ProductId);
}
