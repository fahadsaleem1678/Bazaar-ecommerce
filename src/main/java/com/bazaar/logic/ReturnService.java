package com.bazaar.logic;

import com.bazaar.models.Order;
import com.bazaar.models.OrderStatus;
import com.bazaar.models.ReturnRequest;
import com.bazaar.models.ReturnRequest.ReturnStatus;
import com.bazaar.models.User;
import com.bazaar.db.OrderRepository;
import com.bazaar.db.ReturnRequestRepository;
import com.bazaar.db.UserRepository;

import java.sql.SQLException;
import java.util.List;

/**
 * ReturnService - Handles product return business logic
 * UC009
 */
public class ReturnService {
    
    // COMPOSITION: ReturnService owns and manages these repository components.
    // These repositories are created in the constructor and their lifecycle is tied
    // to the ReturnService instance. This represents a strong "has-a" relationship.
    private final ReturnRequestRepository returnRequestRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    
    // COMPOSITION: ReturnService owns a reference to NotificationService.
    // While NotificationService is passed in via constructor, ReturnService
    // manages its usage and their lifecycle is tied together in this context.
    private final NotificationService notificationService;
    
    public ReturnService(NotificationService notificationService) {
        this.returnRequestRepository = new ReturnRequestRepository();
        this.orderRepository = new OrderRepository();
        this.userRepository = new UserRepository();
        this.notificationService = notificationService;
    }
    
    /**
     * Request product return (UC009)
     * Validates 7-day return window
     */
    public ReturnRequest requestReturn(Long orderId, Long buyerId, String reason) throws SQLException {
        // Validate inputs
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Return reason is required");
        }
        
        // Get order
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        // Validate buyer
        if (!order.getBuyerId().equals(buyerId)) {
            throw new IllegalArgumentException("Order does not belong to this buyer");
        }
        
        // Check order status
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Only delivered orders can be returned");
        }
        
        // Check if within 7-day window
        if (!order.canBeReturned()) {
            throw new IllegalArgumentException("Return window has expired (7 days from delivery)");
        }
        
        // Check if return already requested
        if (returnRequestRepository.findByOrderId(orderId).isPresent()) {
            throw new IllegalArgumentException("Return already requested for this order");
        }
        
        // Get seller ID from order items
        Long sellerId = order.getOrderItems().isEmpty() ? null : 
            order.getOrderItems().get(0).getSellerId();
        
        if (sellerId == null) {
            throw new IllegalArgumentException("Cannot determine seller for return");
        }
        
        // Create return request
        ReturnRequest returnRequest = new ReturnRequest(orderId, buyerId, sellerId, reason);
        returnRequest = returnRequestRepository.save(returnRequest);
        
        // Notify seller (Observer Pattern)
        try {
            User seller = userRepository.findById(sellerId).orElse(null);
            if (seller != null) {
                notificationService.notifySellerOfReturn(seller, orderId, reason);
            }
        } catch (SQLException e) {
            System.err.println("Error notifying seller: " + e.getMessage());
        }
        
        System.out.println("Return request created: " + returnRequest.getId());
        return returnRequest;
    }
    
    /**
     * Approve return request (Seller action)
     */
    public ReturnRequest approveReturn(Long returnRequestId, Long sellerId) throws SQLException {
        ReturnRequest returnRequest = returnRequestRepository.findById(returnRequestId)
            .orElseThrow(() -> new IllegalArgumentException("Return request not found"));
        
        // Validate seller
        if (!returnRequest.getSellerId().equals(sellerId)) {
            throw new IllegalArgumentException("Return request does not belong to this seller");
        }
        
        // Update status
        returnRequest.setStatus(ReturnStatus.APPROVED);
        returnRequest = returnRequestRepository.updateStatus(returnRequestId, ReturnStatus.APPROVED);
        
        // Update order status
        orderRepository.updateStatus(returnRequest.getOrderId(), OrderStatus.RETURNED);
        
        System.out.println("Return approved for order: " + returnRequest.getOrderId());
        return returnRequest;
    }
    
    /**
     * Reject return request (Seller action)
     */
    public ReturnRequest rejectReturn(Long returnRequestId, Long sellerId) throws SQLException {
        ReturnRequest returnRequest = returnRequestRepository.findById(returnRequestId)
            .orElseThrow(() -> new IllegalArgumentException("Return request not found"));
        
        // Validate seller
        if (!returnRequest.getSellerId().equals(sellerId)) {
            throw new IllegalArgumentException("Return request does not belong to this seller");
        }
        
        // Update status
        returnRequest.setStatus(ReturnStatus.REJECTED);
        returnRequest = returnRequestRepository.updateStatus(returnRequestId, ReturnStatus.REJECTED);
        
        System.out.println("Return rejected for order: " + returnRequest.getOrderId());
        return returnRequest;
    }
    
    /**
     * Get return requests for buyer
     */
    public List<ReturnRequest> getBuyerReturns(Long buyerId) throws SQLException {
        return returnRequestRepository.findByBuyerId(buyerId);
    }
    
    /**
     * Get return requests for seller
     */
    public List<ReturnRequest> getSellerReturns(Long sellerId) throws SQLException {
        return returnRequestRepository.findBySellerId(sellerId);
    }
    
    /**
     * Get pending return requests
     */
    public List<ReturnRequest> getPendingReturns() throws SQLException {
        return returnRequestRepository.findPendingRequests();
    }
}

