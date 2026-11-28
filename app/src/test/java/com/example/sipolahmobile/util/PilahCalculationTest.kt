package com.example.sipolahmobile.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PilahCalculationTest {

    @Test
    fun testMoneyCalculator() {
        assertEquals(3200L, MoneyCalculator.lineValue(1.0, 3200L))
        assertEquals(6800L, MoneyCalculator.lineValue(1.0, 6800L))
        assertEquals(8000L, MoneyCalculator.lineValue(2.5, 3200L))
        assertEquals(333L, MoneyCalculator.lineValue(0.333, 1000L))
        assertEquals(1L, MoneyCalculator.lineValue(0.5, 1L))
    }

    @Test
    fun testWeightInputParsing() {
        assertEquals(2.5, WeightInput.parse("2.5")!!, 0.0001)
        assertEquals(2.5, WeightInput.parse("2,5")!!, 0.0001)
        assertEquals(0.333, WeightInput.parse("0.333")!!, 0.0001)
        assertEquals(null, WeightInput.parse("."))
        assertEquals(null, WeightInput.parse(".."))
        assertEquals(null, WeightInput.parse("abc"))
    }

    @Test
    fun testWeightInputValidation() {
        // Valid
        assertTrue(WeightInput.validate("1") is WeightInput.ValidationResult.Valid)
        assertTrue(WeightInput.validate("2.5") is WeightInput.ValidationResult.Valid)
        assertTrue(WeightInput.validate("2,5") is WeightInput.ValidationResult.Valid)
        assertTrue(WeightInput.validate("0.333") is WeightInput.ValidationResult.Valid)

        // Invalid: 0 or negative
        val zero = WeightInput.validate("0")
        assertTrue(zero is WeightInput.ValidationResult.Error && zero.message == "Berat harus lebih dari 0")

        val negative = WeightInput.validate("-1")
        assertTrue(negative is WeightInput.ValidationResult.Error && negative.message == "Berat harus lebih dari 0")

        // Invalid format
        val dotOnly = WeightInput.validate(".")
        assertTrue(dotOnly is WeightInput.ValidationResult.Error && dotOnly.message == "Format berat tidak valid")

        val doubleDot = WeightInput.validate("..")
        assertTrue(doubleDot is WeightInput.ValidationResult.Error && doubleDot.message == "Format berat tidak valid")

        val tooManyDecimals = WeightInput.validate("1.2345")
        assertTrue(tooManyDecimals is WeightInput.ValidationResult.Error && tooManyDecimals.message == "Format berat tidak valid")

        // Exceeding max
        val tooBig = WeightInput.validate("100000")
        assertTrue(tooBig is WeightInput.ValidationResult.Error && tooBig.message == "Berat maksimal 99999 kg")
    }
}
