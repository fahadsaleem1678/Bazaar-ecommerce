package com.bazaar.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity representing buyer purchases
 */
public class Order {
    private Long id;
    
    // AGGREGATION: Order references a Buyer (User) by buyerId.
    // This is an aggregation relationship because User exists independently
    // of Order. The User has its own lifecycle and can exist without having
    // any Orders. Order only stores a reference (ID) to the User.
    private Long buyerId;
    private OrderStatus status;
    private Double totalAmount;
    private Double commissionAmount;
    private Double sellerAmount;
    private String shippingAddress;
    private String paymentMethod;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // COMPOSITION: Order contains a list of OrderItem objects.
    // This is a composition relationship because OrderItem objects are created
    // and owned by the Order. When an Order is deleted, its OrderItems are also
    // deleted. The lifecycle of OrderItems is tied to the Order's lifecycle.
    // This represents a strong "has-a" relationship where OrderItem cannot exist
    // independently of an Order.
    private List<OrderItem> orderItems;

    // Constructors
    public Order() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.orderItems = new ArrayList<>();
    }

    public Order(Long buyerId, String shippingAddress, String paymentMethod) {
        this();
        this.buyerId = buyerId;
        this.shippingAddress = shippingAddress;
        this.paymentMethod = paymentMethod;
    }

    /**
     * Add item to order
     */
    public void addItem(OrderItem item) {
        this.orderItems.add(item);
    }

    /**
     * Calculate total based on order items
     */
    public void calculateTotals() {
        this.totalAmount = orderItems.stream()
            .mapToDouble(item -> item.getPrice() * item.getQuantity())
            .sum();
    }

    /**
     * Set estimated delivery (typically 7 days from order)
     */
    public void setDefaultDeliveryEstimate() {
        this.estimatedDelivery = LocalDateTime.now().plusDays(7);
    }

    /**
     * Check if order can be returned (within 7 days of delivery)
     */
    public boolean canBeReturned() {
        if (this.status != OrderStatus.DELIVERED) {
            return false;
        }
        LocalDateTime returnDeadline = this.updatedAt.plusDays(7);
        return LocalDateTime.now().isBefore(returnDeadline);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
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

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getEstimatedDelivery() {
        return estimatedDelivery;
    }

    public void setEstimatedDelivery(LocalDateTime estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the toString() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific string representation for Order objects.
     */
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", buyerId=" + buyerId +
                ", status=" + status +
                ", totalAmount=" + totalAmount +
                ", itemCount=" + (orderItems != null ? orderItems.size() : 0) +
                '}';
    }
}

