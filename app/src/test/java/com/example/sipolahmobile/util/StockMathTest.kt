package com.example.sipolahmobile.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StockMathTest {

    @Test
    fun `exceeds returns false when weight equals stock`() {
        assertFalse(StockMath.exceeds(42.5, 42.5))
    }

    @Test
    fun `exceeds returns false when weight is less than stock`() {
        assertFalse(StockMath.exceeds(30.0, 42.5))
    }

    @Test
    fun `exceeds returns true when weight is greater than stock`() {
        assertTrue(StockMath.exceeds(42.501, 42.5))
    }

    @Test
    fun `exceeds handles floating point 42_49999999 rounded to 42_5 correctly`() {
        // 42.49999999 dibulatkan 3 desimal HALF_UP menjadi 42.500
        // Jika berat 42.5, tidak melebihi stok 42.49999999
        assertFalse(StockMath.exceeds(42.5, 42.49999999))
    }

    @Test
    fun `exceeds returns true when weight clearly exceeds rounded stock`() {
        assertTrue(StockMath.exceeds(42.51, 42.49999999))
    }
}
