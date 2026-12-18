package dev.hasino.tokojojo.stock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hasino.tokojojo.stock.data.StockDraft
import dev.hasino.tokojojo.stock.data.StockDraftOperation
import dev.hasino.tokojojo.stock.data.StockDraftState
import dev.hasino.tokojojo.stock.ui.components.TokoCard
import dev.hasino.tokojojo.stock.ui.theme.LocalTokoColors
import dev.hasino.tokojojo.stock.ui.theme.PlusJakarta

internal data class DraftActionItem(
    val draft: StockDraft,
    val sending: Boolean,
    val canResend: Boolean,
    val canEdit: Boolean,
    val canDiscard: Boolean,
)

internal fun draftActionItems(
    operation: StockDraftOperation,
    drafts: List<StockDraft>,
    submittingDraftIds: Set<String> = emptySet(),
    userId: String? = null,
    deviceId: String? = null,
): List<DraftActionItem> =
    drafts
        .filter {
            it.operation == operation &&
                (userId == null || it.userId == userId) &&
                (deviceId == null || it.deviceId == deviceId) &&
                (
                    it.state == StockDraftState.DRAFT ||
                        it.state == StockDraftState.SENDING ||
                        it.state == StockDraftState.UNKNOWN_OUTCOME ||
                        it.state == StockDraftState.REJECTED
                )
        }.map { draft ->
            val sending = draft.localDraftId in submittingDraftIds || draft.state == StockDraftState.SENDING
            DraftActionItem(
                draft = draft,
                sending = sending,
                canResend = draft.state != StockDraftState.REJECTED,
                canEdit = draft.state == StockDraftState.REJECTED,
                canDiscard = !sending,
            )
        }

@Composable
fun DraftActions(
    operation: StockDraftOperation,
    drafts: List<StockDraft>,
    submittingDraftIds: Set<String> = emptySet(),
    userId: String? = null,
    deviceId: String? = null,
    onResend: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDiscard: (String) -> Unit,
) {
    val relevant = draftActionItems(operation, drafts, submittingDraftIds, userId, deviceId)
    if (relevant.isEmpty()) return

    var confirmDiscard by remember { mutableStateOf<StockDraft?>(null) }
    val label =
        when (operation) {
            StockDraftOperation.RECEIVE -> "penerimaan"
            StockDraftOperation.ADJUST -> "penyesuaian"
            StockDraftOperation.TRANSFER_CREATE -> "mutasi"
            StockDraftOperation.OPNAME_CREATE -> "opname"
        }

    relevant.forEach { item ->
        val draft = item.draft
        TokoCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text =
                        when (draft.state) {
                            StockDraftState.DRAFT -> "Draft $label belum dikirim"
                            StockDraftState.SENDING -> "Draft $label sedang dikirim"
                            StockDraftState.UNKNOWN_OUTCOME -> "Draft $label perlu dikirim ulang"
                            StockDraftState.REJECTED -> "Draft $label ditolak"
                            StockDraftState.SENT -> "Draft $label terkirim"
                        },
                    color = LocalTokoColors.current.ink,
                    fontFamily = PlusJakarta,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text =
                        when (draft.state) {
                            StockDraftState.DRAFT -> {
                                "Draft tersimpan di perangkat. Kirim ulang saat online atau buang draft ini."
                            }

                            StockDraftState.SENDING -> {
                                "Tunggu hasil pengiriman draft ini."
                            }

                            StockDraftState.UNKNOWN_OUTCOME -> {
                                "Server mungkin sudah menyimpan operasi ini. Kirim ulang data yang sama atau buang draft ini saja."
                            }

                            StockDraftState.REJECTED -> {
                                "Kode: ${draft.lastErrorCode ?: "VALIDATION_FAILED"}. Edit formulir untuk membuat key baru, atau buang draft ini."
                            }

                            StockDraftState.SENT -> {
                                ""
                            }
                        },
                    color = LocalTokoColors.current.inkMuted,
                    fontFamily = PlusJakarta,
                    fontSize = 14.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (item.canEdit) {
                        TextButton(onClick = { onEdit(draft.localDraftId) }) {
                            Text("Edit", fontFamily = PlusJakarta)
                        }
                    } else {
                        TextButton(
                            onClick = { if (!item.sending) onResend(draft.localDraftId) },
                            enabled = item.canResend && !item.sending,
                        ) {
                            if (item.sending) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = LocalTokoColors.current.primary,
                                )
                            } else {
                                Text("Kirim ulang", fontFamily = PlusJakarta)
                            }
                        }
                    }
                    TextButton(
                        onClick = { confirmDiscard = draft },
                        enabled = item.canDiscard,
                    ) {
                        Text("Buang", fontFamily = PlusJakarta)
                    }
                }
            }
        }
    }

    confirmDiscard?.let { draft ->
        AlertDialog(
            onDismissRequest = { confirmDiscard = null },
            title = { Text("Buang draft?") },
            text = {
                Text(
                    if (draft.state == StockDraftState.DRAFT) {
                        "Draft ini belum dikirim ke server dan akan dibuang dari perangkat."
                    } else {
                        "Server mungkin sudah menyimpan operasi ini. Buang hanya draft ini; data yang sudah tersimpan di server tidak dihapus."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDiscard = null
                        onDiscard(draft.localDraftId)
                    },
                ) {
                    Text("Buang draft")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = null }) {
                    Text("Batal")
                }
            },
        )
    }
}
