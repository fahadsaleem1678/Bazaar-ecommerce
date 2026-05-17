package com.bazaar.controllers;

import com.bazaar.controllers.dto.ApiResponse;
import com.bazaar.logic.BazaarFacade;
import com.bazaar.models.Cart;

import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * CartController - Handles shopping cart endpoints
 * UC005: Add to Cart
 * 
 * CRITICAL: This controller ONLY communicates through BazaarFacade (Facade Pattern)
 */
@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {
    
    private final BazaarFacade facade;
    
    public CartController() {
        this.facade = new BazaarFacade();
    }
    
    /**
     * Get user's cart
     * GET /api/cart?userId=1
     */
    @GetMapping
    public ApiResponse<?> getCart(@RequestParam Long userId) {
        try {
            List<Map<String, Object>> cart = facade.getCart(userId);
            Double total = facade.getCartTotal(userId);
            
            Map<String, Object> response = Map.of(
                "items", cart,
                "total", total
            );
            
            return ApiResponse.success(response);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching cart: " + e.getMessage());
        }
    }
    
    /**
     * Add product to cart (UC005)
     * POST /api/cart/add
     */
    @PostMapping("/add")
    public ApiResponse<?> addToCart(@RequestBody Map<String, Object> request) {
        try {
            Long userId = ((Number) request.get("userId")).longValue();
            Long productId = ((Number) request.get("productId")).longValue();
            Integer quantity = ((Number) request.get("quantity")).intValue();
            
            // Add through Facade (Facade Pattern)
            Cart cart = facade.addToCart(userId, productId, quantity);
            
            return ApiResponse.success("Product added to cart", cart);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Error adding to cart: " + e.getMessage());
        }
    }
    
    /**
     * Remove product from cart
     * DELETE /api/cart/{cartId}
     */
    @DeleteMapping("/{cartId}")
    public ApiResponse<?> removeFromCart(@PathVariable Long cartId) {
        try {
            boolean removed = facade.removeFromCart(cartId);
            
            if (removed) {
                return ApiResponse.success("Item removed from cart", null);
            } else {
                return ApiResponse.error("Failed to remove item");
            }
            
        } catch (SQLException e) {
            return ApiResponse.error("Error removing from cart: " + e.getMessage());
        }
    }
    
    /**
     * Clear user's cart
     * DELETE /api/cart/clear?userId=1
     */
    @DeleteMapping("/clear")
    public ApiResponse<?> clearCart(@RequestParam Long userId) {
        try {
            facade.clearCart(userId);
            return ApiResponse.success("Cart cleared successfully", null);
        } catch (SQLException e) {
            return ApiResponse.error("Error clearing cart: " + e.getMessage());
        }
    }
}

