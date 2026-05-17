package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * Transaction Entity for tracking financial records
 * Records commission splits between platform and sellers
 */
public class Transaction {
    private Long id;
    private Long orderId;
    private Long sellerId;
    private Double totalAmount;
    private Double commissionAmount;
    private Double sellerAmount;
    private TransactionType type;
    private LocalDateTime createdAt;

    public enum TransactionType {
        SALE,       // Product sale transaction
        REFUND,     // Refund transaction
        COMMISSION  // Commission payment to platform
    }

    // Constructors
    public Transaction() {
        this.createdAt = LocalDateTime.now();
    }

    public Transaction(Long orderId, Long sellerId, Double totalAmount, 
                      Double commissionAmount, Double sellerAmount, TransactionType type) {
        this();
        this.orderId = orderId;
        this.sellerId = sellerId;
        this.totalAmount = totalAmount;
        this.commissionAmount = commissionAmount;
        this.sellerAmount = sellerAmount;
        this.type = type;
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

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Double getCommissionAmount() {
        return commissionAmount;
    }

    public void setCommissionAmount(Double commissionAmount) {
        this.commissionAmount = commissionAmount;
    }

    public Double getSellerAmount() {
        return sellerAmount;
    }

    public void setSellerAmount(Double sellerAmount) {
        this.sellerAmount = sellerAmount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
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
     * specific string representation for Transaction objects.
     */
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", type=" + type +
                ", totalAmount=" + totalAmount +
                ", commission=" + commissionAmount +
                ", sellerEarnings=" + sellerAmount +
                '}';
    }
}

