package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * Customer Entity - Represents a buyer in the system
 * INHERITANCE: Customer extends the abstract User class, establishing an "is-a" relationship.
 * POLYMORPHISM: Customer IS-A User, so it can be used wherever a User is expected.
 * 
 * The "extends" keyword demonstrates inheritance, where Customer inherits all
 * properties and methods from User and can add its own specific functionality.
 */
public class Customer extends User {
    private String shippingAddress;

    // Constructors
    public Customer() {
        super();
    }

    public Customer(String username, String email, String password, String fullName) {
        super(username, email, password, fullName);
    }

    /**
     * POLYMORPHISM - Method Override:
     * This method overrides the abstract getRole() method from the User class.
     * The @Override annotation indicates this is a polymorphic method that provides
     * a specific implementation for Customer objects.
     */
    @Override
    public Role getRole() {
        return Role.BUYER;
    }

    /**
     * POLYMORPHISM - Method Override:
     * Customer-specific login implementation
     */
    @Override
    public boolean login(String username, String password) {
        // Customer login logic - can add specific validations
        return this.username.equals(username) && this.password.equals(password);
    }

    /**
     * POLYMORPHISM - Method Override:
     * Customer-specific profile update implementation
     */
    @Override
    public void updateProfile(String fullName, String email, String address, String phoneNumber) {
        this.fullName = fullName;
        this.email = email;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.shippingAddress = address; // For customers, address is also shipping address
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Customer-specific method: Place an order
     * This method is specific to Customer and not available in the base User class,
     * demonstrating how inheritance allows adding specialized functionality.
     */
    public void placeOrder() {
        // Customer-specific order placement logic
        System.out.println("Customer " + this.fullName + " is placing an order");
    }

    // Getters and Setters
    public String getShippingAddress() {
        return shippingAddress != null ? shippingAddress : address;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
}

