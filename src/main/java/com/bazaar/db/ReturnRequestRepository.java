package com.bazaar.db;

import com.bazaar.models.ReturnRequest;
import com.bazaar.models.ReturnRequest.ReturnStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ReturnRequestRepository - Data Access Layer for ReturnRequest entity
 * Supports UC009: Product Returns
 */
public class ReturnRequestRepository {
    
    private final DatabaseConnection dbConnection;
    
    public ReturnRequestRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new return request
     */
    public ReturnRequest save(ReturnRequest returnRequest) throws SQLException {
        String sql = "INSERT INTO return_requests (order_id, buyer_id, seller_id, reason, status, requested_at, processed_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, returnRequest.getOrderId());
            stmt.setLong(2, returnRequest.getBuyerId());
            stmt.setLong(3, returnRequest.getSellerId());
            stmt.setString(4, returnRequest.getReason());
            stmt.setString(5, returnRequest.getStatus().name());
            stmt.setTimestamp(6, Timestamp.valueOf(returnRequest.getRequestedAt()));
            stmt.setTimestamp(7, returnRequest.getProcessedAt() != null ? 
                Timestamp.valueOf(returnRequest.getProcessedAt()) : null);
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    returnRequest.setId(generatedKeys.getLong(1));
                }
            }
            
            return returnRequest;
        }
    }
    
    /**
     * Find return request by ID
     */
    public Optional<ReturnRequest> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM return_requests WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToReturnRequest(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find return request by order ID
     */
    public Optional<ReturnRequest> findByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT * FROM return_requests WHERE order_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, orderId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToReturnRequest(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find return requests by buyer ID
     */
    public List<ReturnRequest> findByBuyerId(Long buyerId) throws SQLException {
        String sql = "SELECT * FROM return_requests WHERE buyer_id = ? ORDER BY requested_at DESC";
        List<ReturnRequest> requests = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, buyerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToReturnRequest(rs));
                }
            }
        }
        
        return requests;
    }
    
    /**
     * Find return requests by seller ID
     */
    public List<ReturnRequest> findBySellerId(Long sellerId) throws SQLException {
        String sql = "SELECT * FROM return_requests WHERE seller_id = ? ORDER BY requested_at DESC";
        List<ReturnRequest> requests = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, sellerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToReturnRequest(rs));
                }
            }
        }
        
        return requests;
    }
    
    /**
     * Update return request status
     */
    public ReturnRequest updateStatus(Long id, ReturnStatus newStatus) throws SQLException {
        String sql = "UPDATE return_requests SET status = ?, processed_at = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatus.name());
            stmt.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            stmt.setLong(3, id);
            
            stmt.executeUpdate();
            
            return findById(id).orElse(null);
        }
    }
    
    /**
     * Find all pending return requests
     */
    public List<ReturnRequest> findPendingRequests() throws SQLException {
        String sql = "SELECT * FROM return_requests WHERE status = 'PENDING' ORDER BY requested_at ASC";
        List<ReturnRequest> requests = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                requests.add(mapResultSetToReturnRequest(rs));
            }
        }
        
        return requests;
    }
    
    /**
     * Find all return requests (ADMIN)
     */
    public List<ReturnRequest> findAll() throws SQLException {
        String sql = "SELECT * FROM return_requests ORDER BY requested_at DESC";
        List<ReturnRequest> requests = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                requests.add(mapResultSetToReturnRequest(rs));
            }
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
        
        return requests;
    }
    
    /**
     * Helper method to map ResultSet to ReturnRequest object
     */
    private ReturnRequest mapResultSetToReturnRequest(ResultSet rs) throws SQLException {
        ReturnRequest request = new ReturnRequest();
        request.setId(rs.getLong("id"));
        request.setOrderId(rs.getLong("order_id"));
        request.setBuyerId(rs.getLong("buyer_id"));
        request.setSellerId(rs.getLong("seller_id"));
        request.setReason(rs.getString("reason"));
        request.setStatus(ReturnStatus.valueOf(rs.getString("status")));
        request.setRequestedAt(rs.getTimestamp("requested_at").toLocalDateTime());
        
        Timestamp processedAt = rs.getTimestamp("processed_at");
        if (processedAt != null) {
            request.setProcessedAt(processedAt.toLocalDateTime());
        }
        
        return request;
    }
}

