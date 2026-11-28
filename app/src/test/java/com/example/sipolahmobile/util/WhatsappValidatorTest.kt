package com.example.sipolahmobile.util

import org.junit.Assert.*
import org.junit.Test

class WhatsappValidatorTest {
    @Test
    fun `valid numbers are recognized`() {
        val valid = listOf(
            "081234567890",
            "+6281234567890",
            "0812 3456 7890",
            "+62 812 3456 7890"
        )
        for (num in valid) {
            assertTrue("Should be valid: $num", WhatsappValidator.isValid(num))
        }
    }

    @Test
    fun `invalid numbers are rejected`() {
        val invalid = listOf(
            "07123456789", // does not start with 8 after 0/+62
            "+631234567890", // wrong country code
            "12345", // too short
            "081234" // too short
        )
        for (num in invalid) {
            assertFalse("Should be invalid: $num", WhatsappValidator.isValid(num))
        }
    }

    @Test
    fun `normalize converts to 62 format`() {
        assertEquals("6281234567890", WhatsappValidator.normalize("081234567890"))
        assertEquals("6281234567890", WhatsappValidator.normalize("+6281234567890"))
        assertEquals("6281234567890", WhatsappValidator.normalize("0812 3456 7890"))
    }

    @Test
    fun `formatDisplay produces readable format`() {
        val normalized = "6281234567890"
        assertEquals("081234567890", WhatsappValidator.formatDisplay(normalized))
    }
}
