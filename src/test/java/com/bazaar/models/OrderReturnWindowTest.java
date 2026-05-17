package com.bazaar.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Path / branch coverage for {@link Order#canBeReturned()} (DELIVERED gate + 7-day window).
 */
class OrderReturnWindowTest {

    @Test
    void cannotReturn_whenStatusNotDelivered() {
        Order o = new Order();
        o.setStatus(OrderStatus.PENDING);
        assertFalse(o.canBeReturned());
    }

    @Test
    void canReturn_whenDelivered_withinSevenDays() {
        Order o = new Order();
        o.setStatus(OrderStatus.DELIVERED);
        o.setUpdatedAt(LocalDateTime.now().minusDays(3));
        assertTrue(o.canBeReturned());
    }

    @Test
    void cannotReturn_whenDelivered_afterSevenDays() {
        Order o = new Order();
        o.setStatus(OrderStatus.DELIVERED);
        o.setUpdatedAt(LocalDateTime.now().minusDays(10));
        assertFalse(o.canBeReturned());
    }
}
