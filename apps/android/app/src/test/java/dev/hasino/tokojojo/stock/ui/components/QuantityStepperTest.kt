package dev.hasino.tokojojo.stock.ui.components

import dev.hasino.tokojojo.stock.data.parseQuantity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class QuantityStepperTest {
    @Test
    fun `stepper adds and subtracts half units`() {
        assertEquals(BigDecimal("2.000"), stepQuantity(BigDecimal("1.500"), 1))
        assertEquals(BigDecimal("1.000"), stepQuantity(BigDecimal("1.500"), -1))
    }

    @Test
    fun `stepper keeps typed fractions and never goes below zero`() {
        assertEquals(BigDecimal("0.625"), stepQuantity(BigDecimal("0.125"), 1))
        assertEquals(BigDecimal("0.000"), stepQuantity(BigDecimal("0.125"), -1))
        assertEquals(BigDecimal("0.000"), stepQuantity(BigDecimal("0.000"), -1))
    }

    @Test
    fun `pending trailing separator has no field error while focused with keyboard`() {
        assertNull(quantityStepperFieldError("1,", touched = true, focused = true, imeVisible = true))
        assertNull(quantityStepperFieldError("1.", touched = true, focused = true, imeVisible = true))
    }

    @Test
    fun `pending trailing separator shows field error after blur or keyboard close`() {
        assertEquals(
            "Gunakan angka dengan koma atau titik.",
            quantityStepperFieldError("1,", touched = true, focused = false, imeVisible = true),
        )
        assertEquals(
            "Gunakan angka dengan koma atau titik.",
            quantityStepperFieldError("1.", touched = true, focused = false, imeVisible = true),
        )
        assertEquals(
            "Gunakan angka dengan koma atau titik.",
            quantityStepperFieldError("1,", touched = true, focused = true, imeVisible = false),
        )
        assertEquals(
            "Gunakan angka dengan koma atau titik.",
            quantityStepperFieldError("1.", touched = true, focused = true, imeVisible = false),
        )
    }

    @Test
    fun `malformed and zero input show field error while focused`() {
        assertEquals(
            "Gunakan angka dengan koma atau titik.",
            quantityStepperFieldError("1,2,3", touched = true, focused = true, imeVisible = true),
        )
        assertEquals(
            "Gunakan angka dengan koma atau titik.",
            quantityStepperFieldError(",", touched = true, focused = true, imeVisible = true),
        )
        assertEquals(
            "Gunakan angka dengan koma atau titik.",
            quantityStepperFieldError("1,,", touched = true, focused = true, imeVisible = true),
        )
        assertEquals(
            "Jumlah harus lebih dari nol.",
            quantityStepperFieldError("0", touched = true, focused = true, imeVisible = true),
        )
        assertNull(quantityStepperFieldError("1,", touched = false, focused = true, imeVisible = true))
    }

    @Test
    fun `commit validity follows parseQuantity and rejects pending separator`() {
        assertFalse(quantityStepperCommitValid("1,"))
        assertFalse(quantityStepperCommitValid("1."))
        assertFalse(quantityStepperCommitValid(""))
        assertFalse(quantityStepperCommitValid("0"))
        assertTrue(quantityStepperCommitValid("1,5"))
        assertTrue(quantityStepperCommitValid("1.5"))
        assertEquals(BigDecimal("1.500"), parseQuantity("1,5"))
    }

    @Test
    fun `valid decimal input has no field error and is committable`() {
        assertNull(quantityStepperFieldError("1,5", touched = true, focused = true, imeVisible = true))
        assertTrue(quantityStepperCommitValid("1,5"))
    }
}
