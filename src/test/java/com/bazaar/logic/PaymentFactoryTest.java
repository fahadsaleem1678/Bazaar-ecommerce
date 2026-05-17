package com.bazaar.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-box tests for {@link PaymentFactory}: branch coverage on factory method
 * and {@link PaymentFactory#isPaymentMethodSupported(String)}.
 */
class PaymentFactoryTest {

    @Test
    void createPaymentProcessor_null_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PaymentFactory.createPaymentProcessor(null));
    }

    @Test
    void createPaymentProcessor_empty_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PaymentFactory.createPaymentProcessor(""));
    }

    @Test
    void createPaymentProcessor_returnsCreditCardVariants() {
        assertInstanceOf(CreditCardProcessor.class,
                PaymentFactory.createPaymentProcessor("CREDIT_CARD"));
        assertInstanceOf(CreditCardProcessor.class,
                PaymentFactory.createPaymentProcessor("visa"));
        assertInstanceOf(CreditCardProcessor.class,
                PaymentFactory.createPaymentProcessor("MasterCard"));
        assertInstanceOf(CreditCardProcessor.class,
                PaymentFactory.createPaymentProcessor("card"));
    }

    @Test
    void createPaymentProcessor_returnsCodVariants() {
        assertInstanceOf(CashOnDeliveryProcessor.class,
                PaymentFactory.createPaymentProcessor("CASH_ON_DELIVERY"));
        assertInstanceOf(CashOnDeliveryProcessor.class,
                PaymentFactory.createPaymentProcessor("cod"));
    }

    @Test
    void createPaymentProcessor_unknown_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PaymentFactory.createPaymentProcessor("PAYPAL"));
    }

    @Test
    void isPaymentMethodSupported_coversTrueFalseBranches() {
        assertFalse(PaymentFactory.isPaymentMethodSupported(null));
        assertFalse(PaymentFactory.isPaymentMethodSupported(""));
        assertTrue(PaymentFactory.isPaymentMethodSupported("VISA"));
        assertTrue(PaymentFactory.isPaymentMethodSupported("COD"));
        assertFalse(PaymentFactory.isPaymentMethodSupported("UNKNOWN"));
    }

    @Test
    void getSupportedPaymentMethods_nonEmpty() {
        assertTrue(PaymentFactory.getSupportedPaymentMethods().length >= 2);
    }
}
