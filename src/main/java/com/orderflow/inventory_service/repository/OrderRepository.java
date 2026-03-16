package com.orderflow.inventory_service.repository;


import com.orderflow.inventory_service.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    // "Find all orders that belong to this user"
    // Spring generates the query automatically based on method name
    List<Order> findByUserId(String userId);
}
