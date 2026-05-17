package com.bazaar.controllers;

import com.bazaar.controllers.dto.ApiResponse;
import com.bazaar.controllers.dto.AuthRequest;
import com.bazaar.logic.BazaarFacade;
import com.bazaar.models.Role;
import com.bazaar.models.User;

import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * AuthController - Handles authentication endpoints
 * UC001: Register, UC002: Login
 * 
 * CRITICAL: This controller ONLY communicates through BazaarFacade (Facade Pattern)
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final BazaarFacade facade;
    
    public AuthController() {
        this.facade = new BazaarFacade();
    }
    
    /**
     * Register new user (UC001)
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ApiResponse<?> register(@RequestBody AuthRequest request) {
        try {
            // Validate inputs
            if (request.getUsername() == null || request.getPassword() == null || 
                request.getEmail() == null || request.getRole() == null) {
                return ApiResponse.error("All fields are required");
            }
            
            // Parse role
            Role role;
            try {
                role = Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                return ApiResponse.error("Invalid role. Must be BUYER, SELLER, or ADMIN");
            }
            
            // Register through Facade (Facade Pattern)
            User user = facade.registerUser(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                role,
                request.getFullName() != null ? request.getFullName() : request.getUsername()
            );
            
            // Prepare response
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("role", user.getRole());
            response.put("token", generateToken(user)); // Simple token
            
            return ApiResponse.success("User registered successfully", response);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Login user (UC002)
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody AuthRequest request) {
        try {
            // Validate inputs
            if ((request.getUsername() == null && request.getEmail() == null) || 
                request.getPassword() == null) {
                return ApiResponse.error("Username/Email and password are required");
            }
            
            String usernameOrEmail = request.getUsername() != null ? 
                request.getUsername() : request.getEmail();
            
            // Login through Facade (Facade Pattern)
            User user = facade.loginUser(usernameOrEmail, request.getPassword());
            
            // Prepare response
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("role", user.getRole());
            response.put("fullName", user.getFullName());
            response.put("token", generateToken(user));
            
            return ApiResponse.success("Login successful", response);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Generate simple token (in production, use JWT)
     */
    private String generateToken(User user) {
        // Simple token format: userId:role:timestamp
        // In production, use proper JWT with signing
        return String.format("%d:%s:%d", user.getId(), user.getRole(), System.currentTimeMillis());
    }
}

