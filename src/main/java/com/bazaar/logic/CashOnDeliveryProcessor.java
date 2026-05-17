package com.bazaar.logic;

import java.util.UUID;

/**
 * CashOnDeliveryProcessor - Concrete implementation of PaymentProcessor
 * Handles cash on delivery payments
 * 
 * POLYMORPHISM: This class implements the PaymentProcessor interface.
 * The "implements" keyword establishes an "is-a" relationship, allowing
 * this class to be used polymorphically wherever a PaymentProcessor is expected.
 * This enables runtime polymorphism where the actual implementation is determined
 * at runtime based on the object type.
 */
public class CashOnDeliveryProcessor implements PaymentProcessor {
    
    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the abstract method
     * defined in the PaymentProcessor interface. This demonstrates runtime polymorphism
     * where different PaymentProcessor implementations provide their own behavior
     * for the same method signature.
     */
    @Override
    public String processPayment(Double amount, String paymentDetails) {
        // COD doesn't process payment immediately
        System.out.println("Cash on Delivery order created for Rs " + amount);
        System.out.println("Payment will be collected upon delivery");
        
        // Generate transaction ID
        String transactionId = "COD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("Order confirmed! Transaction ID: " + transactionId);
        
        return transactionId;
    }
    
    /**
     * POLYMORPHISM - Method Override:
     * Overrides the validatePayment method from PaymentProcessor interface.
     * Each payment processor implementation provides its own validation logic.
     */
    @Override
    public boolean validatePayment(String paymentDetails) {
        // COD always valid (no pre-payment required)
        return true;
    }
    
    /**
     * POLYMORPHISM - Method Override:
     * Overrides the getPaymentMethod method from PaymentProcessor interface.
     * Returns the specific payment method name for this implementation.
     */
    @Override
    public String getPaymentMethod() {
        return "CASH_ON_DELIVERY";
    }
}

