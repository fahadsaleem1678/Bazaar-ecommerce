package com.bazaar.controllers;

import com.bazaar.controllers.dto.ApiResponse;
import com.bazaar.logic.BazaarFacade;
import com.bazaar.models.Category;
import com.bazaar.models.Order;
import com.bazaar.models.ReturnRequest;
import com.bazaar.models.Transaction;
import com.bazaar.models.User;

import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DashboardController - Handles dashboard and admin endpoints
 * Admin Functions: Platform Revenue, User Management
 * 
 * CRITICAL: This controller ONLY communicates through BazaarFacade (Facade Pattern)
 * RBAC: Some endpoints require ADMIN role
 */
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {
    
    private final BazaarFacade facade;
    
    public DashboardController() {
        this.facade = new BazaarFacade();
    }
    
    /**
     * Get platform revenue (ADMIN ONLY)
     * GET /api/dashboard/admin/revenue
     */
    @GetMapping("/admin/revenue")
    public ApiResponse<?> getPlatformRevenue() {
        try {
            Double totalRevenue = facade.getTotalPlatformRevenue();
            
            Map<String, Object> response = new HashMap<>();
            response.put("totalRevenue", totalRevenue);
            response.put("currency", "USD");
            
            return ApiResponse.success(response);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching revenue: " + e.getMessage());
        }
    }
    
    /**
     * Get all users (ADMIN ONLY)
     * GET /api/dashboard/admin/users
     */
    @GetMapping("/admin/users")
    public ApiResponse<?> getAllUsers() {
        try {
            List<User> users = facade.getAllUsers();
            return ApiResponse.success(users);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching users: " + e.getMessage());
        }
    }
    
    /**
     * Get all orders (ADMIN ONLY)
     * GET /api/dashboard/admin/orders
     */
    @GetMapping("/admin/orders")
    public ApiResponse<?> getAllOrders() {
        try {
            List<Order> orders = facade.getAllOrders();
            return ApiResponse.success(orders);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching orders: " + e.getMessage());
        }
    }
    
    /**
     * Get all transactions (ADMIN ONLY)
     * GET /api/dashboard/admin/transactions
     */
    @GetMapping("/admin/transactions")
    public ApiResponse<?> getAllTransactions() {
        try {
            List<Transaction> transactions = facade.getAllTransactions();
            return ApiResponse.success(transactions);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching transactions: " + e.getMessage());
        }
    }
    
    /**
     * Get seller earnings
     * GET /api/dashboard/seller/earnings?sellerId=1
     */
    @GetMapping("/seller/earnings")
    public ApiResponse<?> getSellerEarnings(@RequestParam Long sellerId) {
        try {
            Double earnings = facade.getSellerEarnings(sellerId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("sellerId", sellerId);
            response.put("totalEarnings", earnings);
            response.put("currency", "USD");
            
            return ApiResponse.success(response);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching earnings: " + e.getMessage());
        }
    }
    
    /**
     * Get seller's returns
     * GET /api/dashboard/seller/returns?sellerId=1
     */
    @GetMapping("/seller/returns")
    public ApiResponse<?> getSellerReturns(@RequestParam Long sellerId) {
        try {
            List<ReturnRequest> returns = facade.getSellerReturns(sellerId);
            return ApiResponse.success(returns);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching returns: " + e.getMessage());
        }
    }
    
    /**
     * Approve return request (SELLER ONLY)
     * POST /api/dashboard/returns/{returnId}/approve
     */
    @PostMapping("/returns/{returnId}/approve")
    public ApiResponse<?> approveReturn(
            @PathVariable Long returnId,
            @RequestParam Long sellerId) {
        try {
            ReturnRequest returnRequest = facade.approveReturn(returnId, sellerId);
            return ApiResponse.success("Return approved", returnRequest);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error approving return: " + e.getMessage());
        }
    }
    
    /**
     * Reject return request (SELLER ONLY)
     * POST /api/dashboard/returns/{returnId}/reject
     */
    @PostMapping("/returns/{returnId}/reject")
    public ApiResponse<?> rejectReturn(
            @PathVariable Long returnId,
            @RequestParam Long sellerId) {
        try {
            ReturnRequest returnRequest = facade.rejectReturn(returnId, sellerId);
            return ApiResponse.success("Return rejected", returnRequest);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error rejecting return: " + e.getMessage());
        }
    }
    
    /**
     * Get all categories
     * GET /api/dashboard/categories
     */
    @GetMapping("/categories")
    public ApiResponse<?> getAllCategories() {
        try {
            List<Category> categories = facade.getAllCategories();
            return ApiResponse.success(categories);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching categories: " + e.getMessage());
        }
    }
    
    /**
     * Get all return requests (ADMIN ONLY)
     * GET /api/dashboard/admin/returns
     */
    @GetMapping("/admin/returns")
    public ApiResponse<?> getAllReturns() {
        try {
            List<ReturnRequest> returns = facade.getAllReturns();
            return ApiResponse.success(returns);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching returns: " + e.getMessage());
        }
    }
    
    /**
     * Process refund for approved return (ADMIN ONLY)
     * POST /api/dashboard/admin/refund/{returnId}
     */
    @PostMapping("/admin/refund/{returnId}")
    public ApiResponse<?> processRefund(@PathVariable Long returnId) {
        try {
            ReturnRequest returnRequest = facade.processRefund(returnId);
            return ApiResponse.success("Refund processed successfully", returnRequest);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error processing refund: " + e.getMessage());
        }
    }
    
    /**
     * Get user details (ADMIN ONLY)
     * GET /api/dashboard/admin/users/{userId}
     */
    @GetMapping("/admin/users/{userId}")
    public ApiResponse<?> getUserDetails(@PathVariable Long userId) {
        try {
            User user = facade.getUserById(userId);
            user.setPassword(null); // Don't expose password
            return ApiResponse.success(user);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching user details: " + e.getMessage());
        }
    }
    
    /**
     * Delete user (ADMIN ONLY)
     * DELETE /api/dashboard/admin/users/{userId}?adminId=1
     */
    @DeleteMapping("/admin/users/{userId}")
    public ApiResponse<?> deleteUser(
            @PathVariable Long userId,
            @RequestParam Long adminId) {
        try {
            boolean deleted = facade.deleteUser(userId, adminId);
            if (deleted) {
                return ApiResponse.success("User deleted successfully", null);
            } else {
                return ApiResponse.error("Failed to delete user");
            }
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error deleting user: " + e.getMessage());
        }
    }
}

