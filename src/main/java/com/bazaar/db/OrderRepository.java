package com.bazaar.db;

import com.bazaar.models.Order;
import com.bazaar.models.OrderItem;
import com.bazaar.models.OrderStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * OrderRepository - Data Access Layer for Order entity
 */
public class OrderRepository {
    
    private final DatabaseConnection dbConnection;
    
    public OrderRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new order
     */
    public Order save(Order order) throws SQLException {
        String sql = "INSERT INTO orders (buyer_id, status, total_amount, commission_amount, seller_amount, " +
                     "shipping_address, payment_method, estimated_delivery, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setLong(1, order.getBuyerId());
                stmt.setString(2, order.getStatus().name());
                stmt.setDouble(3, order.getTotalAmount());
                stmt.setDouble(4, order.getCommissionAmount());
                stmt.setDouble(5, order.getSellerAmount());
                stmt.setString(6, order.getShippingAddress());
                stmt.setString(7, order.getPaymentMethod());
                stmt.setTimestamp(8, order.getEstimatedDelivery() != null ? 
                    Timestamp.valueOf(order.getEstimatedDelivery()) : null);
                stmt.setTimestamp(9, Timestamp.valueOf(order.getCreatedAt()));
                stmt.setTimestamp(10, Timestamp.valueOf(order.getUpdatedAt()));
                
                stmt.executeUpdate();
                
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        order.setId(generatedKeys.getLong(1));
                    }
                }
            }
            
            // Save order items
            if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                saveOrderItems(conn, order.getId(), order.getOrderItems());
            }
            
            conn.commit(); // Commit transaction
            return order;
            
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Rollback on error
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }
    
    /**
     * Save order items (called during order creation)
     */
    private void saveOrderItems(Connection conn, Long orderId, List<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, seller_id, product_name, quantity, price, commission_rate) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (OrderItem item : items) {
                stmt.setLong(1, orderId);
                stmt.setLong(2, item.getProductId());
                stmt.setLong(3, item.getSellerId());
                stmt.setString(4, item.getProductName());
                stmt.setInt(5, item.getQuantity());
                stmt.setDouble(6, item.getPrice());
                stmt.setDouble(7, item.getCommissionRate());
                
                stmt.executeUpdate();
                
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        item.setId(generatedKeys.getLong(1));
                        item.setOrderId(orderId);
                    }
                }
            }
        }
    }
    
    /**
     * Find order by ID with items
     */
    public Optional<Order> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        
        Connection conn = dbConnection.getConnection();
        Order order = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
            
        try {
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            rs = stmt.executeQuery();
            
                if (rs.next()) {
                order = mapResultSetToOrderSafe(rs);
            }
        } finally {
            // Close ResultSet and Statement explicitly
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            // Don't close connection here - it's managed by Singleton
        }
        
        // Fetch order items after ResultSet is closed to avoid "ResultSet closed" error
        if (order != null) {
            order.setOrderItems(findOrderItemsByOrderId(order.getId()));
            return Optional.of(order);
        }
        
        return Optional.empty();
    }
    
    /**
     * Find order items by order ID
     */
    public List<OrderItem> findOrderItemsByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> items = new ArrayList<>();
        
        // Get a fresh connection to avoid conflicts with other queries
        Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            // Ensure connection is in a clean state
            if (conn.isClosed()) {
                conn = dbConnection.getConnection();
            }
            
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, orderId);
            rs = stmt.executeQuery();
            
            // Read all data immediately while ResultSet is open
                while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getLong("id"));
                item.setOrderId(rs.getLong("order_id"));
                item.setProductId(rs.getLong("product_id"));
                item.setSellerId(rs.getLong("seller_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setPrice(rs.getDouble("price"));
                item.setCommissionRate(rs.getDouble("commission_rate"));
                items.add(item);
            }
        } catch (SQLException e) {
            // If there's an error, try to get a fresh connection
            if (e.getMessage() != null && e.getMessage().contains("ResultSet")) {
                // Close existing resources
                if (rs != null) {
                    try { rs.close(); } catch (SQLException ignored) {}
                }
                if (stmt != null) {
                    try { stmt.close(); } catch (SQLException ignored) {}
                }
                // Retry with fresh connection
                return findOrderItemsByOrderId(orderId);
                }
            throw e;
        } finally {
            // Close ResultSet and Statement explicitly
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            // Don't close connection here - it's managed by Singleton
        }
        
        return items;
    }
    
    /**
     * Find order items for multiple orders in batch (more efficient)
     */
    public Map<Long, List<OrderItem>> findOrderItemsByOrderIds(List<Long> orderIds) throws SQLException {
        if (orderIds == null || orderIds.isEmpty()) {
            return new HashMap<>();
        }
        
        // Build SQL with IN clause
        String placeholders = orderIds.stream().map(id -> "?").collect(Collectors.joining(","));
        String sql = "SELECT * FROM order_items WHERE order_id IN (" + placeholders + ")";
        
        Map<Long, List<OrderItem>> itemsMap = new HashMap<>();
        Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            stmt = conn.prepareStatement(sql);
            for (int i = 0; i < orderIds.size(); i++) {
                stmt.setLong(i + 1, orderIds.get(i));
            }
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getLong("id"));
                item.setOrderId(rs.getLong("order_id"));
                item.setProductId(rs.getLong("product_id"));
                item.setSellerId(rs.getLong("seller_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setPrice(rs.getDouble("price"));
                item.setCommissionRate(rs.getDouble("commission_rate"));
                
                Long orderId = item.getOrderId();
                itemsMap.computeIfAbsent(orderId, k -> new ArrayList<>()).add(item);
            }
        } finally {
            if (rs != null) {
                try { rs.close(); } catch (SQLException e) {}
            }
            if (stmt != null) {
                try { stmt.close(); } catch (SQLException e) {}
            }
        }
        
        return itemsMap;
    }
    
    /**
     * Find orders by buyer ID (UC011)
     */
    public List<Order> findByBuyerId(Long buyerId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE buyer_id = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = null;
        ResultSet rs = null;
            
        try {
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, buyerId);
            rs = stmt.executeQuery();
            
            // Read all data from ResultSet while it's open
            // Read all values into local variables immediately to avoid ResultSet metadata issues
                while (rs.next()) {
                // Read all values immediately into local variables
                Long id = rs.getLong("id");
                Long buyerIdValue = rs.getLong("buyer_id");
                String statusStr = rs.getString("status");
                Double totalAmount = rs.getDouble("total_amount");
                boolean wasNullTotal = rs.wasNull();
                Double commissionAmount = rs.getDouble("commission_amount");
                boolean wasNullCommission = rs.wasNull();
                Double sellerAmount = rs.getDouble("seller_amount");
                boolean wasNullSeller = rs.wasNull();
                String shippingAddress = rs.getString("shipping_address");
                String paymentMethod = rs.getString("payment_method");
                Timestamp estimatedDelivery = rs.getTimestamp("estimated_delivery");
                Timestamp createdAt = rs.getTimestamp("created_at");
                Timestamp updatedAt = rs.getTimestamp("updated_at");
                
                // Now create Order object from local variables
                Order order = new Order();
                order.setId(id);
                order.setBuyerId(buyerIdValue);
                
                if (statusStr != null) {
                    try {
                        order.setStatus(OrderStatus.valueOf(statusStr.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Warning: Invalid order status '" + statusStr + "' for order ID " + id + ". Defaulting to PENDING.");
                        order.setStatus(OrderStatus.PENDING);
                    }
                }
                
                if (!wasNullTotal) {
                    order.setTotalAmount(totalAmount);
                }
                
                if (!wasNullCommission) {
                    order.setCommissionAmount(commissionAmount);
                }
                
                if (!wasNullSeller) {
                    order.setSellerAmount(sellerAmount);
                }
                
                order.setShippingAddress(shippingAddress);
                order.setPaymentMethod(paymentMethod);
                
                if (estimatedDelivery != null) {
                    order.setEstimatedDelivery(estimatedDelivery.toLocalDateTime());
                }
                
                if (createdAt != null) {
                    order.setCreatedAt(createdAt.toLocalDateTime());
                }
                
                if (updatedAt != null) {
                    order.setUpdatedAt(updatedAt.toLocalDateTime());
                }
                
                orders.add(order);
            }
        } finally {
            // Close ResultSet and Statement explicitly
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            // Don't close connection here - it's managed by Singleton
        }
        
        // Then, fetch order items for all orders in batch (more efficient and avoids connection conflicts)
        if (!orders.isEmpty()) {
            List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
            Map<Long, List<OrderItem>> itemsMap = findOrderItemsByOrderIds(orderIds);
            
            for (Order order : orders) {
                order.setOrderItems(itemsMap.getOrDefault(order.getId(), new ArrayList<>()));
            }
        }
        
        return orders;
    }
    
    /**
     * Find orders by seller ID
     */
    public List<Order> findBySellerId(Long sellerId) throws SQLException {
        String sql = "SELECT DISTINCT o.* FROM orders o " +
                     "JOIN order_items oi ON o.id = oi.order_id " +
                     "WHERE oi.seller_id = ? ORDER BY o.created_at DESC";
        List<Order> orders = new ArrayList<>();
        List<Long> orderIds = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = null;
        ResultSet rs = null;
            
        try {
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, sellerId);
            rs = stmt.executeQuery();
            
            // Read all data from ResultSet while it's open
                while (rs.next()) {
                Order order = mapResultSetToOrderSafe(rs);
                    orderIds.add(order.getId());
                    orders.add(order);
            }
        } finally {
            // Close ResultSet and Statement explicitly
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            // Don't close connection here - it's managed by Singleton
        }
        
        // Then, fetch order items for all orders in batch (more efficient and avoids connection conflicts)
        if (!orders.isEmpty()) {
            List<Long> orderIdList = orders.stream().map(Order::getId).collect(Collectors.toList());
            Map<Long, List<OrderItem>> itemsMap = findOrderItemsByOrderIds(orderIdList);
            
        for (Order order : orders) {
                order.setOrderItems(itemsMap.getOrDefault(order.getId(), new ArrayList<>()));
            }
        }
        
        return orders;
    }
    
    /**
     * Find all orders (Admin function)
     */
    public List<Order> findAll() throws SQLException {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        Connection conn = dbConnection.getConnection();
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            // Read all data from ResultSet while it's open
            while (rs.next()) {
                orders.add(mapResultSetToOrderSafe(rs));
            }
        } finally {
            // Close ResultSet and Statement explicitly
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }
            // Don't close connection here - it's managed by Singleton
        }
        
        // Then, fetch order items for all orders in batch (more efficient and avoids connection conflicts)
        if (!orders.isEmpty()) {
            List<Long> orderIdList = orders.stream().map(Order::getId).collect(Collectors.toList());
            Map<Long, List<OrderItem>> itemsMap = findOrderItemsByOrderIds(orderIdList);
            
            for (Order order : orders) {
                order.setOrderItems(itemsMap.getOrDefault(order.getId(), new ArrayList<>()));
            }
        }
        
        return orders;
    }
    
    /**
     * Update order status
     */
    public Order updateStatus(Long orderId, OrderStatus newStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ?, updated_at = ? WHERE id = ?";
        
        Connection conn = dbConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatus.name());
            stmt.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            stmt.setLong(3, orderId);
            
            stmt.executeUpdate();
            
            return findById(orderId).orElse(null);
        } finally {
            // Don't close connection here - it's managed by Singleton
        }
    }
    
    /**
     * Helper method to map ResultSet to Order object with safe null handling
     * This method safely handles null values from the database
     */
    private Order mapResultSetToOrderSafe(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setBuyerId(rs.getLong("buyer_id"));
        
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            try {
                order.setStatus(OrderStatus.valueOf(statusStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.err.println("Warning: Invalid order status '" + statusStr + "' for order ID " + order.getId() + ". Defaulting to PENDING.");
                order.setStatus(OrderStatus.PENDING);
            }
        }
        
        Double totalAmount = rs.getDouble("total_amount");
        if (!rs.wasNull()) {
            order.setTotalAmount(totalAmount);
        }
        
        Double commissionAmount = rs.getDouble("commission_amount");
        if (!rs.wasNull()) {
            order.setCommissionAmount(commissionAmount);
        }
        
        Double sellerAmount = rs.getDouble("seller_amount");
        if (!rs.wasNull()) {
            order.setSellerAmount(sellerAmount);
        }
        
        order.setShippingAddress(rs.getString("shipping_address"));
        order.setPaymentMethod(rs.getString("payment_method"));
        
        Timestamp estimatedDelivery = rs.getTimestamp("estimated_delivery");
        if (estimatedDelivery != null) {
            order.setEstimatedDelivery(estimatedDelivery.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            order.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return order;
    }
    
    /**
     * Helper method to map ResultSet to Order object
     * @deprecated Use mapResultSetToOrderSafe instead for better null handling
     */
    @Deprecated
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        return mapResultSetToOrderSafe(rs);
    }
    
    /**
     * Helper method to map ResultSet to OrderItem object
     */
    private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setSellerId(rs.getLong("seller_id"));
        item.setProductName(rs.getString("product_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getDouble("price"));
        item.setCommissionRate(rs.getDouble("commission_rate"));
        return item;
    }
}

