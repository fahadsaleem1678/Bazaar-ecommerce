package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * Seller Entity - Represents a vendor in the system
 * INHERITANCE: Seller extends the abstract User class, establishing an "is-a" relationship.
 * POLYMORPHISM: Seller IS-A User, so it can be used wherever a User is expected.
 * 
 * The "extends" keyword demonstrates inheritance, where Seller inherits all
 * properties and methods from User and adds seller-specific functionality.
 */
public class Seller extends User {
    private String businessName;
    private Double sellerRating; // Average rating for sellers
    private Integer totalReviews; // Number of reviews received

    // Constructors
    public Seller() {
        super();
        this.sellerRating = 0.0;
        this.totalReviews = 0;
    }

    public Seller(String username, String email, String password, String fullName, String businessName) {
        super(username, email, password, fullName);
        this.businessName = businessName;
        this.sellerRating = 0.0;
        this.totalReviews = 0;
    }

    /**
     * POLYMORPHISM - Method Override:
     * This method overrides the abstract getRole() method from the User class.
     * The @Override annotation indicates this is a polymorphic method that provides
     * a specific implementation for Seller objects.
     */
    @Override
    public Role getRole() {
        return Role.SELLER;
    }

    /**
     * POLYMORPHISM - Method Override:
     * Seller-specific login implementation
     */
    @Override
    public boolean login(String username, String password) {
        // Seller login logic - can add business verification checks
        return this.username.equals(username) && this.password.equals(password);
    }

    /**
     * POLYMORPHISM - Method Override:
     * Seller-specific profile update implementation
     */
    @Override
    public void updateProfile(String fullName, String email, String address, String phoneNumber) {
        this.fullName = fullName;
        this.email = email;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Seller-specific method: Add a product to the catalog
     * This method is specific to Seller and not available in the base User class,
     * demonstrating how inheritance allows adding specialized functionality.
     */
    public void addProduct() {
        // Seller-specific product addition logic
        System.out.println("Seller " + this.businessName + " is adding a product");
    }

    /**
     * Seller-specific method: View earnings
     */
    public void viewEarnings() {
        System.out.println("Seller " + this.businessName + " is viewing earnings");
    }

    // Getters and Setters
    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public Double getSellerRating() {
        return sellerRating;
    }

    public void setSellerRating(Double sellerRating) {
        this.sellerRating = sellerRating;
    }

    public Integer getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(Integer totalReviews) {
        this.totalReviews = totalReviews;
    }
}

