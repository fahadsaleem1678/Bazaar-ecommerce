package com.bazaar.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Branch coverage for {@link CreditCardProcessor#validatePayment(String)}.
 */
class CreditCardProcessorTest {

    private final CreditCardProcessor processor = new CreditCardProcessor();

    @Test
    void validate_nullOrEmpty_false() {
        assertFalse(processor.validatePayment(null));
        assertFalse(processor.validatePayment(""));
    }

    @Test
    void validate_tooShortDigitRun_false() {
        assertFalse(processor.validatePayment("123456789012")); // 12 digits
    }

    @Test
    void validate_minLength13_true() {
        assertTrue(processor.validatePayment("1234567890123"));
    }

    @Test
    void validate_maxLength19_true() {
        assertTrue(processor.validatePayment("1234567890123456789"));
    }

    @Test
    void validate_tooLongDigitRun_false() {
        assertFalse(processor.validatePayment("12345678901234567890")); // 20 digits
    }

    @Test
    void validate_ignoresNonDigitsForLength() {
        assertTrue(processor.validatePayment("1234-5678-9012-3456")); // 16 digits
    }

    @Test
    void getPaymentMethod_constant() {
        assertEquals("CREDIT_CARD", processor.getPaymentMethod());
    }
}
