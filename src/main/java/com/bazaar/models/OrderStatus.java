package com.bazaar.models;

/**
 * Order Status Enumeration for tracking order lifecycle
 */
public enum OrderStatus {
    PENDING,      // Order created, payment pending
    CONFIRMED,    // Payment confirmed
    PROCESSING,   // Seller is preparing the order
    SHIPPED,      // Order has been shipped
    DELIVERED,    // Order delivered to buyer
    CANCELLED,    // Order cancelled
    RETURNED      // Order returned by buyer
}

