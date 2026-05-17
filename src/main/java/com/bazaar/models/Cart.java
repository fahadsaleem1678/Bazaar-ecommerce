package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * Cart Entity representing shopping cart items
 */
public class Cart {
    private Long id;
    // AGGREGATION: Cart references a User by userId.
    // This is an aggregation relationship because User exists independently
    // of Cart. The User has its own lifecycle and can exist without having
    // a Cart. Cart only stores a reference (ID) to the User.
    private Long userId;
    
    // AGGREGATION: Cart references a Product by productId.
    // This is an aggregation relationship because Product exists independently
    // of Cart. The Product has its own lifecycle and can exist without being
    // in any Cart. Cart only stores a reference (ID) to the Product.
    private Long productId;
    private Integer quantity;
    private LocalDateTime addedAt;

    // Constructors
    public Cart() {
        this.addedAt = LocalDateTime.now();
    }

    public Cart(Long userId, Long productId, Integer quantity) {
        this();
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the toString() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific string representation for Cart objects.
     */
    @Override
    public String toString() {
        return "Cart{" +
                "id=" + id +
                ", userId=" + userId +
                ", productId=" + productId +
                ", quantity=" + quantity +
                '}';
    }
}

