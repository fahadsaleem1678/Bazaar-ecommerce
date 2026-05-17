package com.bazaar.logic;

/**
 * PaymentGateway Interface - Defines contract for payment processing
 * 
 * POLYMORPHISM: This interface demonstrates interface-based polymorphism.
 * Any class that implements this interface can be used interchangeably wherever
 * a PaymentGateway is expected. This provides "Protected Variations" (GRASP)
 * by shielding the system from changes in payment methods or providers.
 * 
 * The "interface" keyword defines a contract that implementing classes must follow,
 * enabling polymorphism where different payment gateways (Stripe, PayPal, etc.)
 * can be swapped without changing the code that uses them.
 */
public interface PaymentGateway {
    
    /**
     * Authorize a payment transaction
     * POLYMORPHISM: Each implementing class will provide its own implementation
     * 
     * @param amount The amount to authorize
     * @param paymentDetails Payment details (card number, etc.)
     * @return Authorization transaction ID
     */
    String authorize(Double amount, String paymentDetails);
    
    /**
     * Capture an authorized payment
     * POLYMORPHISM: Each implementing class will provide its own implementation
     * 
     * @param authorizationId The authorization transaction ID
     * @return Capture transaction ID
     */
    String capture(String authorizationId);
    
    /**
     * Refund a payment
     * POLYMORPHISM: Each implementing class will provide its own implementation
     * 
     * @param transactionId The original transaction ID
     * @param amount The amount to refund
     * @return Refund transaction ID
     */
    String refund(String transactionId, Double amount);
    
    /**
     * Get the payment gateway name
     * POLYMORPHISM: Each implementing class will return its specific gateway name
     * 
     * @return Gateway name (e.g., "Stripe", "PayPal", "CreditCard")
     */
    String getGatewayName();
}

