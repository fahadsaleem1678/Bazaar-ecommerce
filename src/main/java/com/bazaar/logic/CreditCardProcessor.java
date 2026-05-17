package com.bazaar.logic;

import java.util.UUID;

/**
 * CreditCardProcessor - Concrete implementation of PaymentProcessor
 * Handles credit card payments (Visa, MasterCard, etc.)
 * 
 * POLYMORPHISM: This class implements the PaymentProcessor interface.
 * The "implements" keyword establishes an "is-a" relationship, allowing
 * this class to be used polymorphically wherever a PaymentProcessor is expected.
 * This enables runtime polymorphism where the actual implementation is determined
 * at runtime based on the object type.
 */
public class CreditCardProcessor implements PaymentProcessor {
    
    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the abstract method
     * defined in the PaymentProcessor interface. This demonstrates runtime polymorphism
     * where different PaymentProcessor implementations provide their own behavior
     * for the same method signature.
     */
    @Override
    public String processPayment(Double amount, String paymentDetails) {
        // Simulate credit card processing
        System.out.println("Processing credit card payment of Rs " + amount);
        System.out.println("Card details: " + maskCardNumber(paymentDetails));
        
        // Simulate payment gateway communication
        try {
            Thread.sleep(500); // Simulate processing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Generate transaction ID
        String transactionId = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("Payment successful! Transaction ID: " + transactionId);
        
        return transactionId;
    }
    
    /**
     * POLYMORPHISM - Method Override:
     * Overrides the validatePayment method from PaymentProcessor interface.
     * Each payment processor implementation provides its own validation logic.
     */
    @Override
    public boolean validatePayment(String paymentDetails) {
        // Basic validation (in real system, would use Luhn algorithm)
        if (paymentDetails == null || paymentDetails.isEmpty()) {
            return false;
        }
        
        // Check if it looks like a card number (16 digits)
        String digitsOnly = paymentDetails.replaceAll("[^0-9]", "");
        return digitsOnly.length() >= 13 && digitsOnly.length() <= 19;
    }
    
    /**
     * POLYMORPHISM - Method Override:
     * Overrides the getPaymentMethod method from PaymentProcessor interface.
     * Returns the specific payment method name for this implementation.
     */
    @Override
    public String getPaymentMethod() {
        return "CREDIT_CARD";
    }
    
    /**
     * Mask card number for security
     */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String digitsOnly = cardNumber.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 4) {
            return "****";
        }
        String lastFour = digitsOnly.substring(digitsOnly.length() - 4);
        return "**** **** **** " + lastFour;
    }
}

