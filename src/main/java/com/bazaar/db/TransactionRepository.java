package com.bazaar.db;

import com.bazaar.models.Transaction;
import com.bazaar.models.Transaction.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * TransactionRepository - Data Access Layer for Transaction entity
 * Tracks financial records and commission splits
 */
public class TransactionRepository {
    
    private final DatabaseConnection dbConnection;
    
    public TransactionRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new transaction
     */
    public Transaction save(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (order_id, seller_id, total_amount, commission_amount, seller_amount, type, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, transaction.getOrderId());
            stmt.setLong(2, transaction.getSellerId());
            stmt.setDouble(3, transaction.getTotalAmount());
            stmt.setDouble(4, transaction.getCommissionAmount());
            stmt.setDouble(5, transaction.getSellerAmount());
            stmt.setString(6, transaction.getType().name());
            stmt.setTimestamp(7, Timestamp.valueOf(transaction.getCreatedAt()));
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    transaction.setId(generatedKeys.getLong(1));
                }
            }
            
            return transaction;
        }
    }
    
    /**
     * Find transaction by ID
     */
    public Optional<Transaction> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTransaction(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find transactions by order ID
     */
    public List<Transaction> findByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE order_id = ?";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, orderId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }
        
        return transactions;
    }
    
    /**
     * Find transactions by seller ID
     */
    public List<Transaction> findBySellerId(Long sellerId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE seller_id = ? ORDER BY created_at DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, sellerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }
        
        return transactions;
    }
    
    /**
     * Calculate total platform revenue (sum of all commissions)
     * Used for Admin Revenue Tracking
     */
    public Double getTotalPlatformRevenue() throws SQLException {
        String sql = "SELECT SUM(commission_amount) as total_revenue FROM transactions WHERE type = 'SALE'";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getDouble("total_revenue");
            }
        }
        
        return 0.0;
    }
    
    /**
     * Calculate total seller earnings
     */
    public Double getTotalSellerEarnings(Long sellerId) throws SQLException {
        String sql = "SELECT SUM(seller_amount) as total_earnings FROM transactions WHERE seller_id = ? AND type = 'SALE'";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, sellerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_earnings");
                }
            }
        }
        
        return 0.0;
    }
    
    /**
     * Find all transactions (Admin function)
     */
    public List<Transaction> findAll() throws SQLException {
        String sql = "SELECT * FROM transactions ORDER BY created_at DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        }
        
        return transactions;
    }
    
    /**
     * Helper method to map ResultSet to Transaction object
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getLong("id"));
        transaction.setOrderId(rs.getLong("order_id"));
        transaction.setSellerId(rs.getLong("seller_id"));
        transaction.setTotalAmount(rs.getDouble("total_amount"));
        transaction.setCommissionAmount(rs.getDouble("commission_amount"));
        transaction.setSellerAmount(rs.getDouble("seller_amount"));
        transaction.setType(TransactionType.valueOf(rs.getString("type")));
        transaction.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return transaction;
    }
}

