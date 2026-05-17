package com.bazaar.controllers;

import com.bazaar.controllers.dto.ApiResponse;
import com.bazaar.logic.BazaarFacade;
import com.bazaar.models.User;

import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

/**
 * UserController - Handles user profile management
 * UC012: Manage Account Settings
 * 
 * CRITICAL: This controller ONLY communicates through BazaarFacade (Facade Pattern)
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    private final BazaarFacade facade;
    
    public UserController() {
        this.facade = new BazaarFacade();
    }
    
    /**
     * Get user profile
     * GET /api/users/profile?userId=1
     */
    @GetMapping("/profile")
    public ApiResponse<?> getUserProfile(@RequestParam Long userId) {
        try {
            User user = facade.getUserById(userId);
            
            // Remove sensitive data
            user.setPassword(null);
            
            return ApiResponse.success(user);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching profile: " + e.getMessage());
        }
    }
    
    /**
     * Update user profile (UC012)
     * PUT /api/users/profile
     */
    @PutMapping("/profile")
    public ApiResponse<?> updateProfile(@RequestBody Map<String, Object> request) {
        try {
            Long userId = ((Number) request.get("userId")).longValue();
            String email = (String) request.get("email");
            String fullName = (String) request.get("fullName");
            String address = (String) request.get("address");
            String phoneNumber = (String) request.get("phoneNumber");
            
            // Update through Facade (Facade Pattern)
            User user = facade.updateUserProfile(userId, email, fullName, address, phoneNumber);
            
            // Remove sensitive data
            user.setPassword(null);
            
            return ApiResponse.success("Profile updated successfully", user);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error updating profile: " + e.getMessage());
        }
    }
    
    /**
     * Change password (UC012)
     * POST /api/users/change-password
     */
    @PostMapping("/change-password")
    public ApiResponse<?> changePassword(@RequestBody Map<String, Object> request) {
        try {
            Long userId = ((Number) request.get("userId")).longValue();
            String oldPassword = (String) request.get("oldPassword");
            String newPassword = (String) request.get("newPassword");
            
            // Change through Facade (Facade Pattern)
            facade.changePassword(userId, oldPassword, newPassword);
            
            return ApiResponse.success("Password changed successfully", null);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error changing password: " + e.getMessage());
        }
    }
}

