package com.orderflow.inventory_service.model;

public enum OrderStatus {
    PENDING,    // Created but not yet paid/confirmed
    CONFIRMED,  // Stock reduced, payment success
    CANCELLED   // User cancelled or Stock missing
}
