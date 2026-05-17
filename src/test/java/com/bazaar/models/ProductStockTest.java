package com.bazaar.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Branch coverage for stock helpers used by cart/checkout flows.
 */
class ProductStockTest {

    @Test
    void isInStock_falseWhenNullOrZero() {
        Product p = new Product();
        p.setStockQuantity(null);
        assertFalse(p.isInStock());
        p.setStockQuantity(0);
        assertFalse(p.isInStock());
    }

    @Test
    void isInStock_trueWhenPositive() {
        Product p = new Product();
        p.setStockQuantity(1);
        assertTrue(p.isInStock());
    }

    @Test
    void hasQuantity_boundaryAndNullStock() {
        Product p = new Product();
        p.setStockQuantity(null);
        assertFalse(p.hasQuantity(1));
        p.setStockQuantity(5);
        assertFalse(p.hasQuantity(6));
        assertTrue(p.hasQuantity(5));
        assertTrue(p.hasQuantity(1));
    }

    @Test
    void reduceStock_onlyWhenSufficient() {
        Product p = new Product(1L, 1L, "x", "d", 10.0, 3);
        p.reduceStock(2);
        assertEquals(1, p.getStockQuantity());
        p.reduceStock(5);
        assertEquals(1, p.getStockQuantity());
    }
}
