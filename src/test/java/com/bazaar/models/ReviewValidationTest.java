package com.bazaar.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Condition / boundary coverage for {@link Review#isValid()} rating rules (1–5).
 */
class ReviewValidationTest {

    @Test
    void valid_atLowerBoundary() {
        Review r = new Review(1L, 1L, 1L, 1L, 1, 5, "ok");
        assertTrue(r.isValid());
    }

    @Test
    void valid_atUpperBoundary() {
        Review r = new Review(1L, 1L, 1L, 1L, 5, 1, "ok");
        assertTrue(r.isValid());
    }

    @Test
    void invalid_whenProductRatingNull() {
        Review r = new Review(1L, 1L, 1L, 1L, null, 3, "x");
        assertFalse(r.isValid());
    }

    @Test
    void invalid_whenSellerRatingBelowRange() {
        Review r = new Review(1L, 1L, 1L, 1L, 3, 0, "x");
        assertFalse(r.isValid());
    }

    @Test
    void invalid_whenProductRatingAboveRange() {
        Review r = new Review(1L, 1L, 1L, 1L, 6, 3, "x");
        assertFalse(r.isValid());
    }
}
