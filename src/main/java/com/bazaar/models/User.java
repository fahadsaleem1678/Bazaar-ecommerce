package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * Abstract User Entity - Base class for all users in the system
 * POLYMORPHISM: This abstract class demonstrates inheritance polymorphism.
 * The "abstract" keyword indicates that this class cannot be instantiated directly
 * and must be extended by concrete subclasses (Customer, Seller, Admin).
 * 
 * INHERITANCE: Customer, Seller, and Admin classes extend this User class,
 * establishing an "is-a" relationship where Customer IS-A User, Seller IS-A User, etc.
 */
public abstract class User {
    protected Long id;
    protected String username;
    protected String email;
    protected String password; // BCrypt encrypted
    protected String fullName;
    protected String address;
    protected String phoneNumber;
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;

    // Constructors
    public User() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public User(String username, String email, String password, String fullName) {
        this();
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
    }

    /**
     * Abstract method - must be implemented by subclasses
     * POLYMORPHISM: Each subclass will provide its own implementation of this method,
     * demonstrating runtime polymorphism where the correct method is called based on
     * the actual object type at runtime.
     */
    public abstract Role getRole();

    /**
     * Abstract method for login functionality
     * POLYMORPHISM: Each user type may have different login requirements
     */
    public abstract boolean login(String username, String password);

    /**
     * Abstract method for updating profile
     * POLYMORPHISM: Each user type may have different profile update logic
     */
    public abstract void updateProfile(String fullName, String email, String address, String phoneNumber);

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the toString() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific string representation for User objects.
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + getRole() +
                '}';
    }
}
