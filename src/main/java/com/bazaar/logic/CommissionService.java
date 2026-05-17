package com.bazaar.logic;

import com.bazaar.models.Category;
import com.bazaar.db.CategoryRepository;

import java.sql.SQLException;

/**
 * CommissionService - Implements the Strategy Design Pattern
 * 
 * GoF STRATEGY PATTERN:
 * This service defines a family of algorithms (commission calculation strategies)
 * and makes them interchangeable. The commission rate varies based on the
 * product's category, allowing the algorithm to vary independently from the
 * clients that use it.
 * 
 * BENEFITS:
 * - Easy to add new commission strategies (new categories)
 * - Encapsulates commission calculation logic
 * - Promotes Open/Closed Principle (open for extension, closed for modification)
 * 
 * CONTEXT: The Category acts as the context that determines which strategy to use
 */
public class CommissionService {
    
    private final CategoryRepository categoryRepository;
    
    public CommissionService() {
        this.categoryRepository = new CategoryRepository();
    }
    
    /**
     * Calculate commission based on product category (STRATEGY PATTERN)
     * Each category represents a different strategy for commission calculation
     * 
     * @param categoryId The category ID
     * @param productPrice The product price
     * @return The commission amount
     */
    public Double calculateCommission(Long categoryId, Double productPrice) {
        try {
            // Get the category (context for strategy selection)
            Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
            
            // Use the category's strategy to calculate commission
            // This demonstrates the Strategy Pattern in action
            return category.calculateCommission(productPrice);
            
        } catch (SQLException e) {
            System.err.println("Error calculating commission: " + e.getMessage());
            // Default strategy: 5% commission
            return productPrice * 0.05;
        }
    }
    
    /**
     * Calculate commission rate percentage
     * 
     * @param categoryId The category ID
     * @return The commission rate percentage
     */
    public Double getCommissionRate(Long categoryId) {
        try {
            Category category = categoryRepository.findById(categoryId)
                .orElse(null);
            
            if (category != null) {
                return category.getCommissionRate();
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting commission rate: " + e.getMessage());
        }
        
        // Default rate: 5%
        return 5.0;
    }
    
    /**
     * Calculate seller earnings after commission
     * 
     * @param categoryId The category ID
     * @param productPrice The product price
     * @return Seller earnings (price - commission)
     */
    public Double calculateSellerEarnings(Long categoryId, Double productPrice) {
        Double commission = calculateCommission(categoryId, productPrice);
        return productPrice - commission;
    }
    
    /**
     * Calculate commission for multiple items
     * 
     * @param categoryId The category ID
     * @param productPrice The product price
     * @param quantity The quantity
     * @return Total commission amount
     */
    public Double calculateBulkCommission(Long categoryId, Double productPrice, Integer quantity) {
        Double singleCommission = calculateCommission(categoryId, productPrice);
        return singleCommission * quantity;
    }
}

