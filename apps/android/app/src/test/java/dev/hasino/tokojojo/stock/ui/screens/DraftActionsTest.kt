package dev.hasino.tokojojo.stock.ui.screens

import dev.hasino.tokojojo.stock.data.StockDraft
import dev.hasino.tokojojo.stock.data.StockDraftOperation
import dev.hasino.tokojojo.stock.data.StockDraftState
import dev.hasino.tokojojo.stock.data.StockDraftStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DraftActionsTest {
    private fun draft(
        localDraftId: String,
        state: StockDraftState,
        operation: StockDraftOperation = StockDraftOperation.RECEIVE,
    ) = StockDraft(
        localDraftId = localDraftId,
        userId = "user-1",
        deviceId = "device-1",
        operation = operation,
        clientRequestId = "key-$localDraftId",
        payloadJson = "{}",
        notes = null,
        reason = null,
        step = StockDraftStep.CREATE,
        state = state,
        createdAt = 1L,
        updatedAt = 1L,
    )

    @Test
    fun `draft actions show DRAFT with resend and discard and load only the sending draft`() {
        val sendingDraft = draft("draft-1", StockDraftState.DRAFT)
        val waitingDraft = draft("draft-2", StockDraftState.DRAFT)
        val rejected = draft("draft-3", StockDraftState.REJECTED)
        val unknown = draft("draft-4", StockDraftState.UNKNOWN_OUTCOME)
        val sent = draft("draft-5", StockDraftState.SENT)
        val otherOperation = draft("draft-6", StockDraftState.DRAFT, StockDraftOperation.ADJUST)

        val items =
            draftActionItems(
                operation = StockDraftOperation.RECEIVE,
                drafts = listOf(sendingDraft, waitingDraft, rejected, unknown, sent, otherOperation),
                submittingDraftIds = setOf("draft-1"),
            )

        assertEquals(listOf("draft-1", "draft-2", "draft-3", "draft-4"), items.map { it.draft.localDraftId })

        val first = items.first { it.draft.localDraftId == "draft-1" }
        assertTrue(first.sending)
        assertTrue(first.canResend)
        assertFalse(first.canEdit)
        assertFalse(first.canDiscard)

        val second = items.first { it.draft.localDraftId == "draft-2" }
        assertFalse(second.sending)
        assertTrue(second.canResend)
        assertFalse(second.canEdit)
        assertTrue(second.canDiscard)

        val rejectedItem = items.first { it.draft.localDraftId == "draft-3" }
        assertTrue(rejectedItem.canEdit)
        assertFalse(rejectedItem.canResend)

        val unknownItem = items.first { it.draft.localDraftId == "draft-4" }
        assertTrue(unknownItem.canResend)
        assertFalse(unknownItem.canEdit)

        assertTrue(draftNeedsAttention(sendingDraft))
        assertTrue(draftNeedsAttention(unknown))
        assertTrue(draftNeedsAttention(rejected))
        assertFalse(draftNeedsAttention(sent))
    }

    @Test
    fun `draft actions exclude drafts from another user or device`() {
        val own = draft("own", StockDraftState.DRAFT)
        val otherUser = draft("other-user", StockDraftState.DRAFT).copy(userId = "user-2")
        val otherDevice = draft("other-device", StockDraftState.DRAFT).copy(deviceId = "device-2")

        val items =
            draftActionItems(
                operation = StockDraftOperation.RECEIVE,
                drafts = listOf(own, otherUser, otherDevice),
                userId = "user-1",
                deviceId = "device-1",
            )

        assertEquals(listOf("own"), items.map { it.draft.localDraftId })
    }
}
