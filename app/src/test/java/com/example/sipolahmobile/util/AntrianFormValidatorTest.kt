package com.example.sipolahmobile.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AntrianFormValidatorTest {

    @Test
    fun `validateName rejects empty or too short names`() {
        assertFalse(AntrianFormValidator.validateName(""))
        assertFalse(AntrianFormValidator.validateName("   "))
        assertFalse(AntrianFormValidator.validateName("A"))
        assertFalse(AntrianFormValidator.validateName(" A "))
    }

    @Test
    fun `validateName accepts valid names`() {
        assertTrue(AntrianFormValidator.validateName("Ab"))
        assertTrue(AntrianFormValidator.validateName("Budi"))
        assertTrue(AntrianFormValidator.validateName("Siti Aminah"))
        assertTrue(AntrianFormValidator.validateName("  Umar  "))
    }

    @Test
    fun `validateWhatsapp validates correct indonesian phone numbers`() {
        assertTrue(AntrianFormValidator.validateWhatsapp("081234567890"))
        assertTrue(AntrianFormValidator.validateWhatsapp("+6281234567890"))
        assertTrue(AntrianFormValidator.validateWhatsapp("0812 3456 7890"))
        assertTrue(AntrianFormValidator.validateWhatsapp("0812-3456-7890"))
    }

    @Test
    fun `validateWhatsapp rejects invalid numbers`() {
        assertFalse(AntrianFormValidator.validateWhatsapp(""))
        assertFalse(AntrianFormValidator.validateWhatsapp("071234567890"))
        assertFalse(AntrianFormValidator.validateWhatsapp("12345"))
        assertFalse(AntrianFormValidator.validateWhatsapp("081234abc"))
    }
}
