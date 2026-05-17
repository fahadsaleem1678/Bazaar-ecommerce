package com.bazaar.models;

import java.time.LocalDateTime;

/**
 * Admin Entity - Represents an administrator in the system
 * INHERITANCE: Admin extends the abstract User class, establishing an "is-a" relationship.
 * POLYMORPHISM: Admin IS-A User, so it can be used wherever a User is expected.
 * 
 * The "extends" keyword demonstrates inheritance, where Admin inherits all
 * properties and methods from User and adds admin-specific functionality.
 */
public class Admin extends User {
    private Integer adminLevel; // Admin privilege level (1-5)

    // Constructors
    public Admin() {
        super();
        this.adminLevel = 1; // Default admin level
    }

    public Admin(String username, String email, String password, String fullName, Integer adminLevel) {
        super(username, email, password, fullName);
        this.adminLevel = adminLevel;
    }

    /**
     * POLYMORPHISM - Method Override:
     * This method overrides the abstract getRole() method from the User class.
     * The @Override annotation indicates this is a polymorphic method that provides
     * a specific implementation for Admin objects.
     */
    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    /**
     * POLYMORPHISM - Method Override:
     * Admin-specific login implementation
     */
    @Override
    public boolean login(String username, String password) {
        // Admin login logic - can add security checks, 2FA, etc.
        return this.username.equals(username) && this.password.equals(password);
    }

    /**
     * POLYMORPHISM - Method Override:
     * Admin-specific profile update implementation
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
     * Admin-specific method: Verify a user
     * This method is specific to Admin and not available in the base User class,
     * demonstrating how inheritance allows adding specialized functionality.
     */
    public void verifyUser(User user) {
        // Admin-specific user verification logic
        System.out.println("Admin " + this.fullName + " is verifying user: " + user.getUsername());
    }

    /**
     * Admin-specific method: Generate system reports
     */
    public void generateReports() {
        System.out.println("Admin " + this.fullName + " is generating system reports");
    }

    // Getters and Setters
    public Integer getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(Integer adminLevel) {
        this.adminLevel = adminLevel;
    }
}

