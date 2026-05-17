package com.bazaar.db;

import com.bazaar.models.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ReviewRepository - Data Access Layer for Review entity
 * Supports UC008: Dual Rating System
 */
public class ReviewRepository {
    
    private final DatabaseConnection dbConnection;
    
    public ReviewRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new review
     */
    public Review save(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (order_id, product_id, seller_id, buyer_id, product_rating, seller_rating, comment, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, review.getOrderId());
            stmt.setLong(2, review.getProductId());
            stmt.setLong(3, review.getSellerId());
            stmt.setLong(4, review.getBuyerId());
            stmt.setInt(5, review.getProductRating());
            stmt.setInt(6, review.getSellerRating());
            stmt.setString(7, review.getComment());
            stmt.setTimestamp(8, Timestamp.valueOf(review.getCreatedAt()));
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    review.setId(generatedKeys.getLong(1));
                }
            }
            
            return review;
        }
    }
    
    /**
     * Find review by order ID
     */
    public Optional<Review> findByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT * FROM reviews WHERE order_id = ? LIMIT 1";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, orderId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToReview(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find review by order ID and product ID (allows one review per product per order)
     */
    public Optional<Review> findByOrderIdAndProductId(Long orderId, Long productId) throws SQLException {
        String sql = "SELECT * FROM reviews WHERE order_id = ? AND product_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, orderId);
            stmt.setLong(2, productId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToReview(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find reviews for a product
     */
    public List<Review> findByProductId(Long productId) throws SQLException {
        String sql = "SELECT * FROM reviews WHERE product_id = ? ORDER BY created_at DESC";
        List<Review> reviews = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, productId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapResultSetToReview(rs));
                }
            }
        }
        
        return reviews;
    }
    
    /**
     * Find reviews for a seller
     */
    public List<Review> findBySellerId(Long sellerId) throws SQLException {
        String sql = "SELECT * FROM reviews WHERE seller_id = ? ORDER BY created_at DESC";
        List<Review> reviews = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, sellerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapResultSetToReview(rs));
                }
            }
        }
        
        return reviews;
    }
    
    /**
     * Calculate average product rating
     */
    public Double getAverageProductRating(Long productId) throws SQLException {
        String sql = "SELECT AVG(product_rating) as avg_rating FROM reviews WHERE product_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, productId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_rating");
                }
            }
        }
        
        return 0.0;
    }
    
    /**
     * Calculate average seller rating
     */
    public Double getAverageSellerRating(Long sellerId) throws SQLException {
        String sql = "SELECT AVG(seller_rating) as avg_rating FROM reviews WHERE seller_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, sellerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_rating");
                }
            }
        }
        
        return 0.0;
    }
    
    /**
     * Count reviews for product
     */
    public Integer countByProductId(Long productId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM reviews WHERE product_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, productId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Count reviews for seller
     */
    public Integer countBySellerId(Long sellerId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM reviews WHERE seller_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, sellerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Helper method to map ResultSet to Review object
     */
    private Review mapResultSetToReview(ResultSet rs) throws SQLException {
        Review review = new Review();
        review.setId(rs.getLong("id"));
        review.setOrderId(rs.getLong("order_id"));
        review.setProductId(rs.getLong("product_id"));
        review.setSellerId(rs.getLong("seller_id"));
        review.setBuyerId(rs.getLong("buyer_id"));
        review.setProductRating(rs.getInt("product_rating"));
        review.setSellerRating(rs.getInt("seller_rating"));
        review.setComment(rs.getString("comment"));
        review.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return review;
    }
}

