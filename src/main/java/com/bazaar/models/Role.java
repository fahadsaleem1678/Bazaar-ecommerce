package com.bazaar.models;

/**
 * ENUM for Role-Based Access Control (RBAC)
 * Defines three user roles in the system
 */
public enum Role {
    ADMIN,   // Full platform access, revenue tracking, user management
    SELLER,  // Product management, order fulfillment, earnings view
    BUYER    // Shopping, cart, orders, reviews
}

