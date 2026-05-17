package com.bazaar.db;

import com.bazaar.models.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CategoryRepository - Data Access Layer for Category entity
 */
public class CategoryRepository {
    
    private final DatabaseConnection dbConnection;
    
    public CategoryRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new category
     */
    public Category save(Category category) throws SQLException {
        String sql = "INSERT INTO categories (name, description, commission_rate) VALUES (?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, category.getName());
            stmt.setString(2, category.getDescription());
            stmt.setDouble(3, category.getCommissionRate());
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setId(generatedKeys.getLong(1));
                }
            }
            
            return category;
        }
    }
    
    /**
     * Find category by ID
     */
    public Optional<Category> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM categories WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCategory(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find category by name
     */
    public Optional<Category> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM categories WHERE name = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCategory(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find all categories
     */
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT * FROM categories ORDER BY name";
        List<Category> categories = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
        
        return categories;
    }
    
    /**
     * Update category
     */
    public Category update(Category category) throws SQLException {
        String sql = "UPDATE categories SET name = ?, description = ?, commission_rate = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, category.getName());
            stmt.setString(2, category.getDescription());
            stmt.setDouble(3, category.getCommissionRate());
            stmt.setLong(4, category.getId());
            
            stmt.executeUpdate();
            return category;
        }
    }
    
    /**
     * Delete category
     */
    public boolean deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Helper method to map ResultSet to Category object
     */
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getLong("id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        category.setCommissionRate(rs.getDouble("commission_rate"));
        return category;
    }
}

