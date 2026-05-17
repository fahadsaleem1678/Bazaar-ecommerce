package com.bazaar.controllers;

import com.bazaar.controllers.dto.ApiResponse;
import com.bazaar.logic.BazaarFacade;
import com.bazaar.models.Order;
import com.bazaar.models.OrderStatus;
import com.bazaar.models.ReturnRequest;
import com.bazaar.models.Review;

import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * OrderController - Handles order-related endpoints
 * UC006: Process Payment, UC007: Track Order, UC008: Review, 
 * UC009: Return, UC011: Order History
 * 
 * CRITICAL: This controller ONLY communicates through BazaarFacade (Facade Pattern)
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    
    private final BazaarFacade facade;
    
    public OrderController() {
        this.facade = new BazaarFacade();
    }
    
    /**
     * Checkout and create order (UC006)
     * POST /api/orders/checkout
     */
    @PostMapping("/checkout")
    public ApiResponse<?> checkout(@RequestBody Map<String, Object> request) {
        try {
            Long buyerId = ((Number) request.get("buyerId")).longValue();
            String shippingAddress = (String) request.get("shippingAddress");
            String paymentMethod = (String) request.get("paymentMethod");
            
            // Process through Facade (Facade Pattern)
            // This triggers: OrderManager -> CommissionService -> PaymentFactory -> NotificationService
            Order order = facade.processCheckout(buyerId, shippingAddress, paymentMethod);
            
            return ApiResponse.success("Order created successfully!", order);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Error processing checkout: " + e.getMessage());
        }
    }
    
    /**
     * Track order (UC007)
     * GET /api/orders/track/{orderId}
     */
    @GetMapping("/track/{orderId}")
    public ApiResponse<?> trackOrder(@PathVariable Long orderId) {
        try {
            Order order = facade.trackOrder(orderId);
            return ApiResponse.success(order);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error tracking order: " + e.getMessage());
        }
    }
    
    /**
     * Get order history (UC011)
     * GET /api/orders/history?buyerId=1
     */
    @GetMapping("/history")
    public ApiResponse<?> getOrderHistory(@RequestParam Long buyerId) {
        try {
            List<Order> orders = facade.getBuyerOrderHistory(buyerId);
            return ApiResponse.success(orders);
        } catch (SQLException e) {
            e.printStackTrace(); // Log the full stack trace
            return ApiResponse.error("Error fetching order history: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace(); // Log the full stack trace
            return ApiResponse.error("Error fetching order history: " + e.getMessage() + " - " + e.getClass().getSimpleName());
        }
    }
    
    /**
     * Get seller's orders
     * GET /api/orders/seller/{sellerId}
     */
    @GetMapping("/seller/{sellerId}")
    public ApiResponse<?> getSellerOrders(@PathVariable Long sellerId) {
        try {
            List<Order> orders = facade.getSellerOrders(sellerId);
            return ApiResponse.success(orders);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching seller orders: " + e.getMessage());
        }
    }
    
    /**
     * Update order status (SELLER ONLY)
     * PUT /api/orders/{orderId}/status
     */
    @PutMapping("/{orderId}/status")
    public ApiResponse<?> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> request) {
        try {
            OrderStatus newStatus = OrderStatus.valueOf(request.get("status"));
            Order order = facade.updateOrderStatus(orderId, newStatus);
            return ApiResponse.success("Order status updated", order);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error updating order status: " + e.getMessage());
        }
    }
    
    /**
     * Cancel order
     * POST /api/orders/{orderId}/cancel
     */
    @PostMapping("/{orderId}/cancel")
    public ApiResponse<?> cancelOrder(
            @PathVariable Long orderId,
            @RequestParam Long userId) {
        try {
            Order order = facade.cancelOrder(orderId, userId);
            return ApiResponse.success("Order cancelled successfully", order);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error cancelling order: " + e.getMessage());
        }
    }
    
    /**
     * Submit review (UC008 - Dual Rating)
     * POST /api/orders/review
     */
    @PostMapping("/review")
    public ApiResponse<?> submitReview(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = ((Number) request.get("orderId")).longValue();
            Long productId = ((Number) request.get("productId")).longValue();
            Long sellerId = ((Number) request.get("sellerId")).longValue();
            Long buyerId = ((Number) request.get("buyerId")).longValue();
            Integer productRating = ((Number) request.get("productRating")).intValue();
            Integer sellerRating = ((Number) request.get("sellerRating")).intValue();
            String comment = (String) request.get("comment");
            
            // Submit through Facade (Facade Pattern)
            Review review = facade.submitReview(orderId, productId, sellerId, buyerId,
                                               productRating, sellerRating, comment);
            
            return ApiResponse.success("Review submitted successfully", review);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error submitting review: " + e.getMessage());
        }
    }
    
    /**
     * Request return (UC009 - 7-day window)
     * POST /api/orders/return
     */
    @PostMapping("/return")
    public ApiResponse<?> requestReturn(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = ((Number) request.get("orderId")).longValue();
            Long buyerId = ((Number) request.get("buyerId")).longValue();
            String reason = (String) request.get("reason");
            
            // Request through Facade (Facade Pattern)
            ReturnRequest returnRequest = facade.requestReturn(orderId, buyerId, reason);
            
            return ApiResponse.success("Return request submitted successfully", returnRequest);
            
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SQLException e) {
            return ApiResponse.error("Error requesting return: " + e.getMessage());
        }
    }
    
    /**
     * Get buyer's return requests
     * GET /api/orders/returns?buyerId=1
     */
    @GetMapping("/returns")
    public ApiResponse<?> getBuyerReturns(@RequestParam Long buyerId) {
        try {
            List<ReturnRequest> returns = facade.getBuyerReturns(buyerId);
            return ApiResponse.success(returns);
        } catch (SQLException e) {
            return ApiResponse.error("Error fetching return requests: " + e.getMessage());
        }
    }
}

