package com.bazaar.db;

import com.bazaar.models.Cart;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CartRepository - Data Access Layer for Cart entity
 */
public class CartRepository {
    
    private final DatabaseConnection dbConnection;
    
    public CartRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Add item to cart
     */
    public Cart save(Cart cart) throws SQLException {
        String sql = "INSERT INTO cart (user_id, product_id, quantity, added_at) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, cart.getUserId());
            stmt.setLong(2, cart.getProductId());
            stmt.setInt(3, cart.getQuantity());
            stmt.setTimestamp(4, Timestamp.valueOf(cart.getAddedAt()));
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    cart.setId(generatedKeys.getLong(1));
                }
            }
            
            return cart;
        }
    }
    
    /**
     * Find cart item by user and product
     */
    public Optional<Cart> findByUserIdAndProductId(Long userId, Long productId) throws SQLException {
        String sql = "SELECT * FROM cart WHERE user_id = ? AND product_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, productId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCart(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find all cart items for a user
     */
    public List<Cart> findByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM cart WHERE user_id = ? ORDER BY added_at DESC";
        List<Cart> cartItems = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    cartItems.add(mapResultSetToCart(rs));
                }
            }
        }
        
        return cartItems;
    }
    
    /**
     * Update cart item quantity
     */
    public Cart update(Cart cart) throws SQLException {
        String sql = "UPDATE cart SET quantity = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, cart.getQuantity());
            stmt.setLong(2, cart.getId());
            
            stmt.executeUpdate();
            return cart;
        }
    }
    
    /**
     * Remove item from cart
     */
    public boolean deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM cart WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Clear all cart items for a user
     */
    public boolean clearCart(Long userId) throws SQLException {
        String sql = "DELETE FROM cart WHERE user_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Helper method to map ResultSet to Cart object
     */
    private Cart mapResultSetToCart(ResultSet rs) throws SQLException {
        Cart cart = new Cart();
        cart.setId(rs.getLong("id"));
        cart.setUserId(rs.getLong("user_id"));
        cart.setProductId(rs.getLong("product_id"));
        cart.setQuantity(rs.getInt("quantity"));
        cart.setAddedAt(rs.getTimestamp("added_at").toLocalDateTime());
        return cart;
    }
}

