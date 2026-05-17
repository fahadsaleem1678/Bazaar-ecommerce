package com.bazaar.logic;

import com.bazaar.models.Order;
import com.bazaar.models.OrderStatus;
import com.bazaar.models.Product;
import com.bazaar.models.Review;
import com.bazaar.models.User;
import com.bazaar.db.OrderRepository;
import com.bazaar.db.ProductRepository;
import com.bazaar.db.ReviewRepository;
import com.bazaar.db.UserRepository;

import java.sql.SQLException;
import java.util.List;

/**
 * ReviewService - Handles review and rating business logic
 * UC008: Dual Rating System
 */
public class ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    public ReviewService() {
        this.reviewRepository = new ReviewRepository();
        this.orderRepository = new OrderRepository();
        this.productRepository = new ProductRepository();
        this.userRepository = new UserRepository();
    }
    
    /**
     * Submit review with dual ratings (UC008)
     * Rates both product quality and seller service
     */
    public Review submitReview(Long orderId, Long productId, Long sellerId, Long buyerId,
                              Integer productRating, Integer sellerRating, String comment) throws SQLException {
        // Validate order
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        // Check if order belongs to buyer
        if (!order.getBuyerId().equals(buyerId)) {
            throw new IllegalArgumentException("Order does not belong to this buyer");
        }
        
        // Check if order is delivered
        if (order.getStatus() == null || !order.getStatus().equals(OrderStatus.DELIVERED)) {
            throw new IllegalArgumentException("Can only review delivered orders. Current status: " + 
                (order.getStatus() != null ? order.getStatus() : "null"));
        }
        
        // Check if this specific product in this order has already been reviewed
        if (reviewRepository.findByOrderIdAndProductId(orderId, productId).isPresent()) {
            throw new IllegalArgumentException("This product has already been reviewed for this order");
        }
        
        // Create review
        Review review = new Review(orderId, productId, sellerId, buyerId, 
                                  productRating, sellerRating, comment);
        
        // Validate review
        if (!review.isValid()) {
            throw new IllegalArgumentException("Ratings must be between 1 and 5");
        }
        
        // Save review
        review = reviewRepository.save(review);
        
        // Update product rating
        updateProductRating(productId);
        
        // Update seller rating
        updateSellerRating(sellerId);
        
        System.out.println("Review submitted successfully!");
        return review;
    }
    
    /**
     * Update product's average rating
     */
    private void updateProductRating(Long productId) throws SQLException {
        Double avgRating = reviewRepository.getAverageProductRating(productId);
        Integer totalReviews = reviewRepository.countByProductId(productId);
        
        productRepository.updateProductRating(productId, avgRating, totalReviews);
        System.out.println("Product rating updated: " + avgRating + " (" + totalReviews + " reviews)");
    }
    
    /**
     * Update seller's average rating
     */
    private void updateSellerRating(Long sellerId) throws SQLException {
        Double avgRating = reviewRepository.getAverageSellerRating(sellerId);
        Integer totalReviews = reviewRepository.countBySellerId(sellerId);
        
        userRepository.updateSellerRating(sellerId, avgRating, totalReviews);
        System.out.println("Seller rating updated: " + avgRating + " (" + totalReviews + " reviews)");
    }
    
    /**
     * Get reviews for a product
     */
    public List<Review> getProductReviews(Long productId) throws SQLException {
        return reviewRepository.findByProductId(productId);
    }
    
    /**
     * Get reviews for a seller
     */
    public List<Review> getSellerReviews(Long sellerId) throws SQLException {
        return reviewRepository.findBySellerId(sellerId);
    }
    
    /**
     * Check if order can be reviewed
     */
    public boolean canReviewOrder(Long orderId, Long buyerId) throws SQLException {
        Order order = orderRepository.findById(orderId).orElse(null);
        
        if (order == null || !order.getBuyerId().equals(buyerId)) {
            return false;
        }
        
        if (order.getStatus() == null || !order.getStatus().equals(OrderStatus.DELIVERED)) {
            return false;
        }
        
        // Check if this specific product in this order has already been reviewed
        // Note: This method is used for general checking, so we check if order is reviewable
        // For specific product checking, use findByOrderIdAndProductId
        return true; // Allow checking per product
    }
}

