package com.bazaar.controllers;

import com.bazaar.controllers.dto.ApiResponse;
import com.bazaar.logic.BazaarFacade;
import com.bazaar.models.Product;

import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * ProductController - Handles product-related endpoints
 * UC003: Manage Products, UC004: Search Products
 * 
 * CRITICAL: This controller ONLY communicates through BazaarFacade (Facade Pattern)
 * RBAC: Sellers can create/update/delete their own products
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    private final BazaarFacade facade;
    
    public ProductController() {
        this.facade = new BazaarFacade();
    }
    
    /**
     * Get all products
     * GET /api/products
     */
    @GetMapping
    public ApiResponse<?> getAllProducts() {
        try {
            List<Product> products = facade.getAllProducts();
            return ApiResponse.success(products);
        } catch (SQLException e) {
            e.printStackTrace();
            return ApiResponse.error("Error fetching products: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("Unexpected error: " + e.getMessage());
        }
    }
    
    /**
     * Get product by ID
     * GET /api/products/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<?> getProductById(@PathVariable Long id) {
        try {
            Product product = facade.getProductById(id);
            return ApiResponse.success(product);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching product: " + e.getMessage());
        }
    }
    
    /**
     * Search products (UC004)
     * GET /api/products/search?keyword=laptop
     */
    @GetMapping("/search")
    public ApiResponse<?> searchProducts(@RequestParam String keyword) {
        try {
            List<Product> products = facade.searchProducts(keyword);
            return ApiResponse.success(products);
        } catch (SQLException e) {
            return ApiResponse.error("Error searching products: " + e.getMessage());
        }
    }
    
    /**
     * Filter products by price range (UC004)
     * GET /api/products/filter?minPrice=100&maxPrice=500
     */
    @GetMapping("/filter")
    public ApiResponse<?> filterProducts(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        try {
            List<Product> products = facade.filterProductsByPrice(minPrice, maxPrice);
            return ApiResponse.success(products);
        } catch (SQLException e) {
            return ApiResponse.error("Error filtering products: " + e.getMessage());
        }
    }
    
    /**
     * Get seller's products
     * GET /api/products/seller/{sellerId}
     */
    @GetMapping("/seller/{sellerId}")
    public ApiResponse<?> getSellerProducts(@PathVariable Long sellerId) {
        try {
            List<Product> products = facade.getSellerProducts(sellerId);
            return ApiResponse.success(products);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching seller products: " + e.getMessage());
        }
    }
    
    /**
     * Create product (UC003 - SELLER ONLY)
     * POST /api/products
     * RBAC: Only sellers can create products
     */
    @PostMapping
    public ApiResponse<?> createProduct(@RequestBody Map<String, Object> request) {
        try {
            // Extract fields
            Long sellerId = ((Number) request.get("sellerId")).longValue();
            Long categoryId = ((Number) request.get("categoryId")).longValue();
            String name = (String) request.get("name");
            String description = (String) request.get("description");
            Double price = ((Number) request.get("price")).doubleValue();
            Integer stockQuantity = ((Number) request.get("stockQuantity")).intValue();
            
            // Create through Facade (Facade Pattern)
            Product product = facade.createProduct(sellerId, categoryId, name, 
                                                  description, price, stockQuantity);
            
            return ApiResponse.success("Product created successfully", product);
            
        } catch (Exception e) {
            return ApiResponse.error("Error creating product: " + e.getMessage());
        }
    }
    
    /**
     * Update product (UC003 - SELLER ONLY, OWNER VALIDATION)
     * PUT /api/products/{id}
     * RBAC: Sellers can only update their own products
     */
    @PutMapping("/{id}")
    public ApiResponse<?> updateProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Long sellerId = ((Number) request.get("sellerId")).longValue();
            Long categoryId = ((Number) request.get("categoryId")).longValue();
            String name = (String) request.get("name");
            String description = (String) request.get("description");
            Double price = ((Number) request.get("price")).doubleValue();
            Integer stockQuantity = ((Number) request.get("stockQuantity")).intValue();
            
            // Update through Facade (ownership validation inside)
            Product product = facade.updateProduct(id, sellerId, categoryId, name, 
                                                  description, price, stockQuantity);
            
            return ApiResponse.success("Product updated successfully", product);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Error updating product: " + e.getMessage());
        }
    }
    
    /**
     * Delete product (UC003 - SELLER ONLY, OWNER VALIDATION)
     * DELETE /api/products/{id}
     * RBAC: Sellers can only delete their own products
     */
    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteProduct(
            @PathVariable Long id,
            @RequestParam Long sellerId) {
        try {
            // Delete through Facade (ownership validation inside)
            boolean deleted = facade.deleteProduct(id, sellerId);
            
            if (deleted) {
                return ApiResponse.success("Product deleted successfully", null);
            } else {
                return ApiResponse.error("Failed to delete product");
            }
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error deleting product: " + e.getMessage());
        }
    }
}

