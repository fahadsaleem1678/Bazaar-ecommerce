package com.bazaar.models;

/**
 * OrderItem Entity representing individual products within an order
 */
public class OrderItem {
    private Long id;
    private Long orderId;
    // AGGREGATION: OrderItem references a Product by productId.
    // This is an aggregation relationship because Product exists independently
    // of OrderItem. The Product has its own lifecycle and can exist without
    // being part of an OrderItem. OrderItem only stores a reference (ID) to
    // the Product, not the Product object itself. This represents a weak
    // "has-a" relationship where Product can exist independently.
    private Long productId;
    
    // AGGREGATION: OrderItem references a Seller (User) by sellerId.
    // This is an aggregation relationship because the Seller (User) exists
    // independently of OrderItem. The User has its own lifecycle and can exist
    // without being referenced by an OrderItem.
    private Long sellerId;
    
    // Stored product name (snapshot at time of order)
    private String productName;
    private Integer quantity;
    private Double price; // Price at time of purchase
    private Double commissionRate; // Commission rate at time of purchase

    // Constructors
    public OrderItem() {}

    public OrderItem(Long productId, Long sellerId, String productName, 
                     Integer quantity, Double price, Double commissionRate) {
        this.productId = productId;
        this.sellerId = sellerId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.commissionRate = commissionRate;
    }

    /**
     * Calculate subtotal for this item
     */
    public Double getSubtotal() {
        return price * quantity;
    }

    /**
     * Calculate commission for this item
     */
    public Double getCommission() {
        return getSubtotal() * (commissionRate / 100.0);
    }

    /**
     * Calculate seller earnings for this item
     */
    public Double getSellerEarnings() {
        return getSubtotal() - getCommission();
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

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(Double commissionRate) {
        this.commissionRate = commissionRate;
    }

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the toString() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific string representation for OrderItem objects.
     */
    @Override
    public String toString() {
        return "OrderItem{" +
                "productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}

