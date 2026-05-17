package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * ReturnRequest Entity for UC009: Product Returns
 * Handles return requests within 7-day window after delivery
 */
public class ReturnRequest {
    private Long id;
    private Long orderId;
    private Long buyerId;
    private Long sellerId;
    private String reason;
    private ReturnStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime processedAt;

    public enum ReturnStatus {
        PENDING,    // Return requested, awaiting seller approval
        APPROVED,   // Seller approved the return
        REJECTED,   // Seller rejected the return
        COMPLETED   // Return processed and refund issued
    }

    // Constructors
    public ReturnRequest() {
        this.requestedAt = LocalDateTime.now();
        this.status = ReturnStatus.PENDING;
    }

    public ReturnRequest(Long orderId, Long buyerId, Long sellerId, String reason) {
        this();
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.reason = reason;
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

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public ReturnStatus getStatus() {
        return status;
    }

    public void setStatus(ReturnStatus status) {
        this.status = status;
        if (status != ReturnStatus.PENDING) {
            this.processedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the toString() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific string representation for ReturnRequest objects.
     */
    @Override
    public String toString() {
        return "ReturnRequest{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", status=" + status +
                ", reason='" + reason + '\'' +
                '}';
    }
}

