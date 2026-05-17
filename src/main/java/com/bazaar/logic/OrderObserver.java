package com.bazaar.logic;

import com.bazaar.models.Order;

/**
 * OrderObserver Interface for Observer Pattern
 * Defines the contract for all observers that want to be notified of order events
 */
public interface OrderObserver {
    
    /**
     * Called when an order is created
     * 
     * @param order The newly created order
     */
    void onOrderCreated(Order order);
    
    /**
     * Called when an order status is updated
     * 
     * @param order The updated order
     */
    void onOrderStatusChanged(Order order);
    
    /**
     * Called when an order is cancelled
     * 
     * @param order The cancelled order
     */
    void onOrderCancelled(Order order);
}

