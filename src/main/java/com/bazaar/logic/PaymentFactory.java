package com.bazaar.logic;

/**
 * PaymentFactory - Implements the Factory Method Design Pattern
 * 
 * GoF FACTORY METHOD PATTERN:
 * This factory encapsulates the logic of creating specific payment processor
 * instances without exposing the instantiation logic to the client.
 * It defines an interface for creating objects but lets subclasses (or in this
 * case, conditional logic) decide which class to instantiate.
 * 
 * BENEFITS:
 * - Loose coupling between client code and payment processor implementations
 * - Easy to add new payment methods without modifying client code
 * - Centralized object creation logic
 * - Promotes Open/Closed Principle
 * 
 * USAGE: Controllers call this factory instead of directly instantiating payment processors
 */
public class PaymentFactory {
    
    /**
     * Factory Method to create appropriate payment processor
     * This is the core of the Factory Pattern
     * 
     * POLYMORPHISM: This method demonstrates polymorphism by returning different
     * implementations of the PaymentProcessor interface. The return type is
     * PaymentProcessor (the interface), but the actual object returned can be
     * CreditCardProcessor, CashOnDeliveryProcessor, or any other implementation.
     * This allows the client code to work with the interface without knowing
     * the specific implementation class, enabling runtime polymorphism.
     * 
     * @param paymentMethod The payment method type (CREDIT_CARD, CASH_ON_DELIVERY, etc.)
     * @return Appropriate PaymentProcessor implementation (polymorphic return type)
     * @throws IllegalArgumentException if payment method is not supported
     */
    public static PaymentProcessor createPaymentProcessor(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be null or empty");
        }
        
        // POLYMORPHISM: Factory decides which concrete class to instantiate based on input.
        // All returned objects implement PaymentProcessor interface, demonstrating polymorphism.
        switch (paymentMethod.toUpperCase()) {
            case "CREDIT_CARD":
            case "VISA":
            case "MASTERCARD":
            case "CARD":
                // Returns CreditCardProcessor instance (polymorphic as PaymentProcessor)
                return new CreditCardProcessor();
                
            case "CASH_ON_DELIVERY":
            case "COD":
                // Returns CashOnDeliveryProcessor instance (polymorphic as PaymentProcessor)
                return new CashOnDeliveryProcessor();
                
            // Easy to add more payment methods here without changing client code
            // case "PAYPAL":
            //     return new PayPalProcessor();
            // case "BANK_TRANSFER":
            //     return new BankTransferProcessor();
                
            default:
                throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
        }
    }
    
    /**
     * Check if a payment method is supported
     * 
     * @param paymentMethod The payment method to check
     * @return true if supported, false otherwise
     */
    public static boolean isPaymentMethodSupported(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            return false;
        }
        
        String method = paymentMethod.toUpperCase();
        return method.equals("CREDIT_CARD") || 
               method.equals("VISA") || 
               method.equals("MASTERCARD") || 
               method.equals("CARD") ||
               method.equals("CASH_ON_DELIVERY") || 
               method.equals("COD");
    }
    
    /**
     * Get list of supported payment methods
     * 
     * @return Array of supported payment method names
     */
    public static String[] getSupportedPaymentMethods() {
        return new String[]{"CREDIT_CARD", "CASH_ON_DELIVERY"};
    }
}

