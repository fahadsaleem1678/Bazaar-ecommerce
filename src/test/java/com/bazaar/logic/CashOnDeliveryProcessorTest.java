package com.bazaar.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CashOnDeliveryProcessorTest {

    private final CashOnDeliveryProcessor processor = new CashOnDeliveryProcessor();

    @Test
    void validate_alwaysTrue() {
        assertTrue(processor.validatePayment(null));
        assertTrue(processor.validatePayment(""));
    }

    @Test
    void processPayment_returnsCodPrefixedId() {
        String tid = processor.processPayment(100.0, null);
        assertNotNull(tid);
        assertTrue(tid.startsWith("COD-"));
    }

    @Test
    void getPaymentMethod_constant() {
        assertEquals("CASH_ON_DELIVERY", processor.getPaymentMethod());
    }
}
