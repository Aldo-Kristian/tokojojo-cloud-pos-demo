package dev.hasino.tokojojo.stock.ui.screens

import dev.hasino.tokojojo.stock.data.parseQuantity
import dev.hasino.tokojojo.stock.ui.components.quantityActionError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferQuantityTest {
    @Test
    fun `transfer add line rejects incomplete quantity with clear message`() {
        assertEquals(
            "Jumlah belum valid. Lengkapi angka dengan maksimal 3 desimal.",
            transferAddLineQuantityError(quantityValid = false),
        )
        assertNull(transferAddLineQuantityError(quantityValid = true))
        assertEquals("Gunakan angka dengan koma atau titik.", quantityActionError("1,", allowZero = false))
        assertEquals("Gunakan angka dengan koma atau titik.", quantityActionError("1.", allowZero = false))
        assertTrue(parseQuantity("1,5") != null)
        assertNull(quantityActionError("1,5", allowZero = false))
    }
}
