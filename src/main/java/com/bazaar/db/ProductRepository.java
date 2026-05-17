package com.bazaar.db;

import com.bazaar.models.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ProductRepository - Data Access Layer for Product entity
 */
public class ProductRepository {
    
    private final DatabaseConnection dbConnection;
    
    public ProductRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new product
     */
    public Product save(Product product) throws SQLException {
        String sql = "INSERT INTO products (seller_id, category_id, name, description, price, stock_quantity, image_url, product_rating, total_reviews, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, product.getSellerId());
            stmt.setLong(2, product.getCategoryId());
            stmt.setString(3, product.getName());
            stmt.setString(4, product.getDescription());
            stmt.setDouble(5, product.getPrice());
            stmt.setInt(6, product.getStockQuantity());
            stmt.setString(7, product.getImageUrl());
            stmt.setDouble(8, product.getProductRating());
            stmt.setInt(9, product.getTotalReviews());
            stmt.setTimestamp(10, Timestamp.valueOf(product.getCreatedAt()));
            stmt.setTimestamp(11, Timestamp.valueOf(product.getUpdatedAt()));
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getLong(1));
                }
            }
            
            return product;
        }
    }
    
    /**
     * Find product by ID
     */
    public Optional<Product> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduct(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find all products
     */
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT * FROM products ORDER BY created_at DESC";
        List<Product> products = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
        
        return products;
    }
    
    /**
     * Find products by seller ID
     */
    public List<Product> findBySellerId(Long sellerId) throws SQLException {
        String sql = "SELECT * FROM products WHERE seller_id = ? ORDER BY created_at DESC";
        List<Product> products = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, sellerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        
        return products;
    }
    
    /**
     * Find products by category ID
     */
    public List<Product> findByCategoryId(Long categoryId) throws SQLException {
        String sql = "SELECT * FROM products WHERE category_id = ? ORDER BY created_at DESC";
        List<Product> products = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, categoryId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
        
        return products;
    }
    
    /**
     * Search products by name (UC004)
     */
    public List<Product> searchByName(String keyword) throws SQLException {
        String sql = "SELECT * FROM products WHERE name LIKE ? OR description LIKE ? ORDER BY created_at DESC";
        List<Product> products = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
        
        return products;
    }
    
    /**
     * Filter products by price range (UC004)
     */
    public List<Product> filterByPriceRange(Double minPrice, Double maxPrice) throws SQLException {
        String sql = "SELECT * FROM products WHERE price BETWEEN ? AND ? ORDER BY price ASC";
        List<Product> products = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, minPrice);
            stmt.setDouble(2, maxPrice);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
        
        return products;
    }
    
    /**
     * Update product
     */
    public Product update(Product product) throws SQLException {
        String sql = "UPDATE products SET category_id = ?, name = ?, description = ?, price = ?, " +
                     "stock_quantity = ?, image_url = ?, product_rating = ?, total_reviews = ?, updated_at = ? " +
                     "WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, product.getCategoryId());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setDouble(4, product.getPrice());
            stmt.setInt(5, product.getStockQuantity());
            stmt.setString(6, product.getImageUrl());
            stmt.setDouble(7, product.getProductRating());
            stmt.setInt(8, product.getTotalReviews());
            stmt.setTimestamp(9, Timestamp.valueOf(product.getUpdatedAt()));
            stmt.setLong(10, product.getId());
            
            stmt.executeUpdate();
            return product;
        }
    }
    
    /**
     * Update product rating
     */
    public void updateProductRating(Long productId, Double newRating, Integer totalReviews) throws SQLException {
        String sql = "UPDATE products SET product_rating = ?, total_reviews = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, newRating);
            stmt.setInt(2, totalReviews);
            stmt.setTimestamp(3, Timestamp.valueOf(java.time.LocalDateTime.now()));
            stmt.setLong(4, productId);
            
            stmt.executeUpdate();
        }
    }
    
    /**
     * Check if product has any orders
     */
    public boolean hasOrders(Long productId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM order_items WHERE product_id = ?";
        
        Connection conn = dbConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, productId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
        
        return false;
    }
    
    /**
     * Delete product
     */
    public boolean deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        
        Connection conn = dbConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
    }
    
    /**
     * Helper method to map ResultSet to Product object
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setSellerId(rs.getLong("seller_id"));
        product.setCategoryId(rs.getLong("category_id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getDouble("price"));
        product.setStockQuantity(rs.getInt("stock_quantity"));
        
        // Handle nullable fields
        String imageUrl = rs.getString("image_url");
        product.setImageUrl(rs.wasNull() ? null : imageUrl);
        
        product.setProductRating(rs.getDouble("product_rating"));
        product.setTotalReviews(rs.getInt("total_reviews"));
        
        // Handle timestamps
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return product;
    }
}

