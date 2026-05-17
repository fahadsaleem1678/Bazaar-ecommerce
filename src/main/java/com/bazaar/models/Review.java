package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * Review Entity implementing UC008: Dual Rating System
 * Buyers can rate both the product quality and the seller service
 */
public class Review {
    private Long id;
    private Long orderId;
    private Long productId;
    private Long sellerId;
    private Long buyerId;
    private Integer productRating; // Rating for product (1-5)
    private Integer sellerRating;  // Rating for seller (1-5)
    private String comment;
    private LocalDateTime createdAt;

    // Constructors
    public Review() {
        this.createdAt = LocalDateTime.now();
    }

    public Review(Long orderId, Long productId, Long sellerId, Long buyerId,
                  Integer productRating, Integer sellerRating, String comment) {
        this();
        this.orderId = orderId;
        this.productId = productId;
        this.sellerId = sellerId;
        this.buyerId = buyerId;
        this.productRating = productRating;
        this.sellerRating = sellerRating;
        this.comment = comment;
    }

    /**
     * Validate rating values (must be between 1 and 5)
     */
    public boolean isValid() {
        return isRatingValid(productRating) && isRatingValid(sellerRating);
    }

    private boolean isRatingValid(Integer rating) {
        return rating != null && rating >= 1 && rating <= 5;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public Integer getProductRating() {
        return productRating;
    }

    public void setProductRating(Integer productRating) {
        this.productRating = productRating;
    }

    public Integer getSellerRating() {
        return sellerRating;
    }

    public void setSellerRating(Integer sellerRating) {
        this.sellerRating = sellerRating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the toString() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific string representation for Review objects.
     */
    @Override
    public String toString() {
        return "Review{" +
                "productRating=" + productRating +
                ", sellerRating=" + sellerRating +
                ", comment='" + comment + '\'' +
                '}';
    }
}

