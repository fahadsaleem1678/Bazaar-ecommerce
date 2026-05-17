package com.bazaar.logic;

import com.bazaar.models.Order;
import com.bazaar.models.User;
import com.bazaar.db.UserRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * NotificationService - Implements the Observer Design Pattern
 * 
 * GoF OBSERVER PATTERN:
 * This service acts as the Subject in the Observer pattern. When an order
 * event occurs (created, status changed, cancelled), it notifies all registered
 * observers (EmailService, SellerDashboard, BuyerNotifications, etc.).
 * 
 * BENEFITS:
 * - Loose coupling between order management and notification logic
 * - Easy to add new notification channels (SMS, Push, etc.) without modifying order logic
 * - Supports one-to-many dependency between objects
 * - Promotes Open/Closed Principle
 * 
 * USAGE: OrderManager notifies this service when order events occur
 * 
 * POLYMORPHISM: This class implements the OrderObserver interface.
 * The "implements" keyword establishes an "is-a" relationship, allowing
 * this class to be used polymorphically wherever an OrderObserver is expected.
 */
public class NotificationService implements OrderObserver {
    
    // COMPOSITION: NotificationService owns and manages the list of observers.
    // The observers list is created and destroyed with the NotificationService instance,
    // indicating a strong "has-a" relationship where the lifecycle is tied together.
    private final List<OrderObserver> observers;
    
    // COMPOSITION: NotificationService owns the UserRepository instance.
    // The repository is created in the constructor and its lifecycle is tied to this service.
    private final UserRepository userRepository;
    
    public NotificationService() {
        this.observers = new ArrayList<>();
        this.userRepository = new UserRepository();
    }
    
    /**
     * Register an observer (OBSERVER PATTERN)
     * Allows dynamic subscription to order events
     * 
     * @param observer The observer to register
     */
    public void addObserver(OrderObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
            System.out.println("Observer registered: " + observer.getClass().getSimpleName());
        }
    }
    
    /**
     * Unregister an observer
     * 
     * @param observer The observer to remove
     */
    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
        System.out.println("Observer removed: " + observer.getClass().getSimpleName());
    }
    
    /**
     * Notify all observers of order creation (OBSERVER PATTERN)
     * 
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the method
     * defined in the OrderObserver interface. This demonstrates runtime polymorphism
     * where different OrderObserver implementations provide their own behavior
     * for order creation events.
     */
    @Override
    public void onOrderCreated(Order order) {
        System.out.println("=== Order Created Notification ===");
        System.out.println("Order ID: " + order.getId());
        System.out.println("Total Amount: Rs " + order.getTotalAmount());
        
        // Send notification to buyer
        try {
            User buyer = userRepository.findById(order.getBuyerId()).orElse(null);
            if (buyer != null) {
                sendEmailToBuyer(buyer, order, "Order Confirmed");
            }
            
            // Send notifications to all sellers involved
            if (order.getOrderItems() != null) {
                for (var item : order.getOrderItems()) {
                    User seller = userRepository.findById(item.getSellerId()).orElse(null);
                    if (seller != null) {
                        sendEmailToSeller(seller, order, item.getProductName());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error sending notifications: " + e.getMessage());
        }
        
        // Notify all registered observers
        for (OrderObserver observer : observers) {
            observer.onOrderCreated(order);
        }
    }
    
    /**
     * Notify all observers of order status change (OBSERVER PATTERN)
     * 
     * POLYMORPHISM - Method Override:
     * Overrides the onOrderStatusChanged method from OrderObserver interface.
     * Provides specific implementation for handling order status change notifications.
     */
    @Override
    public void onOrderStatusChanged(Order order) {
        System.out.println("=== Order Status Changed Notification ===");
        System.out.println("Order ID: " + order.getId());
        System.out.println("New Status: " + order.getStatus());
        
        try {
            User buyer = userRepository.findById(order.getBuyerId()).orElse(null);
            if (buyer != null) {
                sendEmailToBuyer(buyer, order, "Order Status Updated: " + order.getStatus());
            }
        } catch (SQLException e) {
            System.err.println("Error sending status update: " + e.getMessage());
        }
        
        // Notify all registered observers
        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(order);
        }
    }
    
    /**
     * Notify all observers of order cancellation (OBSERVER PATTERN)
     * 
     * POLYMORPHISM - Method Override:
     * Overrides the onOrderCancelled method from OrderObserver interface.
     * Provides specific implementation for handling order cancellation notifications.
     */
    @Override
    public void onOrderCancelled(Order order) {
        System.out.println("=== Order Cancelled Notification ===");
        System.out.println("Order ID: " + order.getId());
        
        try {
            User buyer = userRepository.findById(order.getBuyerId()).orElse(null);
            if (buyer != null) {
                sendEmailToBuyer(buyer, order, "Order Cancelled");
            }
            
            // Notify sellers
            if (order.getOrderItems() != null) {
                for (var item : order.getOrderItems()) {
                    User seller = userRepository.findById(item.getSellerId()).orElse(null);
                    if (seller != null) {
                        sendEmailToSeller(seller, order, "Order Cancelled: " + item.getProductName());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error sending cancellation notifications: " + e.getMessage());
        }
        
        // Notify all registered observers
        for (OrderObserver observer : observers) {
            observer.onOrderCancelled(order);
        }
    }
    
    /**
     * Send email notification to buyer (simulated)
     */
    private void sendEmailToBuyer(User buyer, Order order, String subject) {
        System.out.println("📧 Sending email to buyer: " + buyer.getEmail());
        System.out.println("Subject: " + subject);
        System.out.println("Order ID: " + order.getId());
        System.out.println("Status: " + order.getStatus());
        System.out.println("Estimated Delivery: " + order.getEstimatedDelivery());
        System.out.println("---");
    }
    
    /**
     * Send email notification to seller (simulated)
     */
    private void sendEmailToSeller(User seller, Order order, String productName) {
        System.out.println("📧 Sending email to seller: " + seller.getEmail());
        System.out.println("New order for your product: " + productName);
        System.out.println("Order ID: " + order.getId());
        System.out.println("Prepare for shipment!");
        System.out.println("---");
    }
    
    /**
     * Send return request notification to seller
     */
    public void notifySellerOfReturn(User seller, Long orderId, String reason) {
        System.out.println("📧 Sending return notification to seller: " + seller.getEmail());
        System.out.println("Return request for Order ID: " + orderId);
        System.out.println("Reason: " + reason);
        System.out.println("Please review the return request in your dashboard");
        System.out.println("---");
    }
}

