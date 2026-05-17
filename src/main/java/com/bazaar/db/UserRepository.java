package com.bazaar.db;

import com.bazaar.models.Role;
import com.bazaar.models.User;
import com.bazaar.models.Customer;
import com.bazaar.models.Seller;
import com.bazaar.models.Admin;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * UserRepository - Data Access Layer for User entity
 * Handles all database operations related to users
 */
public class UserRepository {
    
    private final DatabaseConnection dbConnection;
    
    public UserRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new user in the database
     */
    public User save(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, password, role, full_name, address, phone_number, seller_rating, total_reviews, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getRole().name());
            stmt.setString(5, user.getFullName());
            stmt.setString(6, user.getAddress());
            stmt.setString(7, user.getPhoneNumber());
            // POLYMORPHISM: Get sellerRating and totalReviews based on actual object type
            double sellerRating = (user instanceof Seller) ? ((Seller) user).getSellerRating() : 0.0;
            int totalReviews = (user instanceof Seller) ? ((Seller) user).getTotalReviews() : 0;
            stmt.setDouble(8, sellerRating);
            stmt.setInt(9, totalReviews);
            stmt.setTimestamp(10, Timestamp.valueOf(user.getCreatedAt()));
            stmt.setTimestamp(11, Timestamp.valueOf(user.getUpdatedAt()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getLong(1));
                }
            }
            
            return user;
        }
    }
    
    /**
     * Find user by ID
     */
    public Optional<User> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find user by username
     */
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find user by email
     */
    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Update user information
     */
    public User update(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, email = ?, password = ?, full_name = ?, " +
                     "address = ?, phone_number = ?, seller_rating = ?, total_reviews = ?, updated_at = ? " +
                     "WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getFullName());
            stmt.setString(5, user.getAddress());
            stmt.setString(6, user.getPhoneNumber());
            // POLYMORPHISM: Get sellerRating and totalReviews based on actual object type
            double sellerRating = (user instanceof Seller) ? ((Seller) user).getSellerRating() : 0.0;
            int totalReviews = (user instanceof Seller) ? ((Seller) user).getTotalReviews() : 0;
            stmt.setDouble(7, sellerRating);
            stmt.setInt(8, totalReviews);
            stmt.setTimestamp(9, Timestamp.valueOf(user.getUpdatedAt()));
            stmt.setLong(10, user.getId());
            
            stmt.executeUpdate();
            return user;
        }
    }
    
    /**
     * Update seller rating
     * POLYMORPHISM: This method works with User objects, but only updates
     * seller-specific fields when the user is actually a Seller instance.
     */
    public void updateSellerRating(Long sellerId, Double newRating, Integer totalReviews) throws SQLException {
        String sql = "UPDATE users SET seller_rating = ?, total_reviews = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, newRating);
            stmt.setInt(2, totalReviews);
            stmt.setTimestamp(3, Timestamp.valueOf(java.time.LocalDateTime.now()));
            stmt.setLong(4, sellerId);
            
            stmt.executeUpdate();
        }
    }
    
    /**
     * Helper method to get seller rating from a User object
     * POLYMORPHISM: Uses instanceof to check the actual type and cast appropriately
     */
    public Double getSellerRating(User user) {
        if (user instanceof Seller) {
            return ((Seller) user).getSellerRating();
        }
        return 0.0;
    }
    
    /**
     * Helper method to get total reviews from a User object
     * POLYMORPHISM: Uses instanceof to check the actual type and cast appropriately
     */
    public Integer getTotalReviews(User user) {
        if (user instanceof Seller) {
            return ((Seller) user).getTotalReviews();
        }
        return 0;
    }
    
    /**
     * Find all users (Admin function)
     */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        
        return users;
    }
    
    /**
     * Find users by role
     */
    public List<User> findByRole(Role role) throws SQLException {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY created_at DESC";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        }
        
        return users;
    }
    
    /**
     * Delete user by ID
     */
    public boolean deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Helper method to map ResultSet to User object
     * POLYMORPHISM: This method demonstrates runtime polymorphism by creating
     * the appropriate subclass (Customer, Seller, or Admin) based on the role
     * stored in the database. The returned User reference can point to any of
     * these concrete types, and the actual type is determined at runtime.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        User user;
        
        // POLYMORPHISM: Create the appropriate subclass based on role
        // This demonstrates runtime polymorphism where the actual object type
        // is determined at runtime based on the role value from the database
        switch (role) {
            case BUYER:
                user = new Customer();
                break;
            case SELLER:
                user = new Seller();
                // Set seller-specific fields
                ((Seller) user).setSellerRating(rs.getDouble("seller_rating"));
                ((Seller) user).setTotalReviews(rs.getInt("total_reviews"));
                break;
            case ADMIN:
                user = new Admin();
                // Admin level could be stored in a separate field if needed
                ((Admin) user).setAdminLevel(1); // Default admin level
                break;
            default:
                throw new SQLException("Unknown role: " + role);
        }
        
        // Set common fields from base User class
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setAddress(rs.getString("address"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        
        return user;
    }
}

