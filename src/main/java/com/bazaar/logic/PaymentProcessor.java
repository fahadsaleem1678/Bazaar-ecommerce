package com.bazaar.logic;

/**
 * PaymentProcessor Interface for Factory Pattern
 * Defines the contract for all payment processors
 */
public interface PaymentProcessor {
    
    /**
     * Process payment
     * 
     * @param amount The payment amount
     * @param paymentDetails Additional payment details
     * @return Payment transaction ID
     */
    String processPayment(Double amount, String paymentDetails);
    
    /**
     * Validate payment details
     * 
     * @param paymentDetails Payment details to validate
     * @return true if valid, false otherwise
     */
    boolean validatePayment(String paymentDetails);
    
    /**
     * Get payment method name
     * 
     * @return Payment method name
     */
    String getPaymentMethod();
}

