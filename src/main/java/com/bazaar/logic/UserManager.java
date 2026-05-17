package com.bazaar.logic;

import com.bazaar.models.Role;
import com.bazaar.models.User;
import com.bazaar.models.Customer;
import com.bazaar.models.Seller;
import com.bazaar.models.Admin;
import com.bazaar.db.UserRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * UserManager - Handles user-related business logic
 * UC001, UC002, UC012
 */
public class UserManager {
    
    private final UserRepository userRepository;
    
    public UserManager() {
        this.userRepository = new UserRepository();
    }
    
    /**
     * Register a new user (UC001)
     */
    public User registerUser(String username, String email, String password, 
                            Role role, String fullName) throws SQLException {
        // Validation
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (email == null || !isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        
        // Check if username already exists
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        // Check if email already exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        
        // POLYMORPHISM: Create the appropriate User subclass based on role
        // This demonstrates runtime polymorphism where the actual object type
        // is determined at runtime based on the role parameter
        User user;
        switch (role) {
            case BUYER:
                user = new Customer(username, email, password, fullName);
                break;
            case SELLER:
                user = new Seller(username, email, password, fullName, fullName); // Using fullName as businessName
                break;
            case ADMIN:
                user = new Admin(username, email, password, fullName, 1); // Default admin level
                break;
            default:
                throw new IllegalArgumentException("Invalid role: " + role);
        }
        return userRepository.save(user);
    }
    
    /**
     * Authenticate user (UC002)
     */
    public User loginUser(String usernameOrEmail, String password) throws SQLException {
        // Try finding by username first
        Optional<User> userOpt = userRepository.findByUsername(usernameOrEmail);
        
        // If not found, try by email
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(usernameOrEmail);
        }
        
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        
        User user = userOpt.get();
        
        // Verify password (plain text comparison)
        if (!password.equals(user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        
        System.out.println("User logged in successfully: " + user.getUsername() + " (Role: " + user.getRole() + ")");
        return user;
    }
    
    /**
     * Update user profile (UC012)
     */
    public User updateUserProfile(Long userId, String email, String fullName, 
                                  String address, String phoneNumber) throws SQLException {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Update fields
        if (email != null && isValidEmail(email)) {
            user.setEmail(email);
        }
        if (fullName != null && !fullName.trim().isEmpty()) {
            user.setFullName(fullName);
        }
        if (address != null) {
            user.setAddress(address);
        }
        if (phoneNumber != null) {
            user.setPhoneNumber(phoneNumber);
        }
        
        user.setUpdatedAt(java.time.LocalDateTime.now());
        return userRepository.update(user);
    }
    
    /**
     * Change password (UC012)
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) throws SQLException {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Verify old password (plain text comparison)
        if (!oldPassword.equals(user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        // Validate new password (no length constraints)
        if (newPassword == null) {
            throw new IllegalArgumentException("New password cannot be null");
        }
        
        // Update password (store as plain text)
        user.setPassword(newPassword);
        user.setUpdatedAt(java.time.LocalDateTime.now());
        userRepository.update(user);
        
        System.out.println("Password changed successfully for user: " + user.getUsername());
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(Long userId) throws SQLException {
        return userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
    
    /**
     * Get all users (Admin function)
     */
    public List<User> getAllUsers() throws SQLException {
        return userRepository.findAll();
    }
    
    /**
     * Get users by role (Admin function)
     */
    public List<User> getUsersByRole(Role role) throws SQLException {
        return userRepository.findByRole(role);
    }
    
    /**
     * Delete user by ID (Admin function)
     */
    public boolean deleteUser(Long userId) throws SQLException {
        // Check if user exists
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Delete user
        return userRepository.deleteById(userId);
    }
    
    // Password encryption removed - passwords are now stored as plain text
    
    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}

