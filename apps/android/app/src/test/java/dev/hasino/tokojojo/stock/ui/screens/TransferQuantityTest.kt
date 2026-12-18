package dev.hasino.tokojojo.stock.ui.screens

import dev.hasino.tokojojo.stock.data.parseQuantity
import dev.hasino.tokojojo.stock.ui.components.quantityInputError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class TransferQuantityTest {
    @Test
    fun `transfer add line uses the field validation messages`() {
        listOf(
            "" to "Jumlah wajib diisi.",
            "0" to "Jumlah harus lebih dari nol.",
            "1," to "Gunakan angka dengan koma atau titik.",
            "1." to "Gunakan angka dengan koma atau titik.",
            "1,2345" to "Maksimal 3 angka desimal.",
        ).forEach { (raw, expected) ->
            assertEquals(expected, transferAddLineQuantityError(raw))
            assertEquals(
                quantityInputError(raw, allowZero = false),
                transferAddLineQuantityError(raw),
            )
        }
        assertNull(transferAddLineQuantityError("1,5"))
        assertEquals(BigDecimal("1.500"), parseQuantity("1,5"))
    }
}
