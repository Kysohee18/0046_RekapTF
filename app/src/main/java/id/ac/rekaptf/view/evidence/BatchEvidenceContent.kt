package id.ac.rekaptf.view.evidence

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import id.ac.rekaptf.R
import id.ac.rekaptf.ocr.EvidenceReader
import id.ac.rekaptf.ocr.SupportedEvidenceKind
import id.ac.rekaptf.ui.theme.RekapColor
import id.ac.rekaptf.ui.theme.RekapShape
import id.ac.rekaptf.ui.theme.RekapSize
import id.ac.rekaptf.ui.theme.RekapSpacing
import id.ac.rekaptf.view.components.InfoPanel
import id.ac.rekaptf.view.components.PrimaryAction
import id.ac.rekaptf.view.components.Progress
import id.ac.rekaptf.view.components.SecondaryAction
import id.ac.rekaptf.viewmodel.BatchImage
import id.ac.rekaptf.viewmodel.BatchResult
import id.ac.rekaptf.viewmodel.EvidenceBatchState
import id.ac.rekaptf.viewmodel.MaxEvidenceImages
import kotlinx.coroutines.CancellationException

private data class BatchPreview(val uri: Uri, val bitmap: Bitmap?)

@Composable
internal fun BatchEvidenceContent(
    state: EvidenceBatchState,
    reader: EvidenceReader,
    demo: Boolean,
    onReselect: () -> Unit,
    onManual: () -> Unit,
    onProcess: () -> Unit,
    onStop: () -> Unit,
    onBatchDrafts: () -> Unit,
    /** Buka satu draf siap diperiksa tanpa menutup daftar hasil per gambar. */
    onOpenDraft: (String) -> Unit = {},
    onReadAi: (Int, SupportedEvidenceKind) -> Unit,
) {
    var previewIndex by remember(state.items.map(BatchImage::uri)) { mutableIntStateOf(0) }
    val showPreview = !state.started && !state.busy
    val previewUri = state.items.getOrNull(previewIndex)?.uri?.takeIf { showPreview }
    val preview by produceState<BatchPreview?>(null, reader, previewUri) {
        value = null
        if (previewUri != null) {
            val bitmap = try {
                reader.preview(previewUri)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
            value = BatchPreview(previewUri, bitmap)
        }
    }
    val saved = state.items.count { it.result == BatchResult.Saved }
    val pending = state.items.count { it.result == BatchResult.Pending }
    val unknown = state.items.any { it.result == BatchResult.Unknown }
    val canOpenDrafts = saved > 0 || unknown
    val currentPreview = preview?.takeIf { it.uri == previewUri }

    val allFailed = state.items.isNotEmpty() && state.items.all {
        it.result == BatchResult.Unreadable || it.result == BatchResult.Unsupported
    }
    Column(
        Modifier.fillMaxWidth()
            .background(if (allFailed) RekapColor.DangerSurface else RekapColor.Accent, RekapShape.BentoLarge)
            .padding(RekapSpacing.Card),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
    ) {
        Text(
            if (showPreview) stringResource(R.string.evidence_selection_count, state.items.size, MaxEvidenceImages)
            else stringResource(R.string.evidence_batch_summary, saved, state.items.size),
            color = if (allFailed) RekapColor.Danger else RekapColor.OnPop,
            style = MaterialTheme.typography.titleLarge,
        )
        if (saved > 0) {
            Text(stringResource(R.string.design_draft_outside_total), color = RekapColor.OnPop,
                style = MaterialTheme.typography.bodyMedium)
        }
    }
    if (state.busy) {
        Progress()
        val processingIndex = state.items.indexOfFirst { it.result == BatchResult.Processing }
        if (processingIndex >= 0) {
            Text(stringResource(R.string.evidence_batch_progress, processingIndex + 1, state.items.size))
        }
    }
    if (previewUri != null) {
        val bitmap = currentPreview?.bitmap
        when {
            currentPreview == null -> Text(stringResource(R.string.design_evidence_loading))
            bitmap == null -> Text(stringResource(R.string.evidence_batch_preview_error))
            else -> {
                val image = remember(bitmap) { bitmap.asImageBitmap() }
                Image(
                    bitmap = image,
                    contentDescription = stringResource(R.string.evidence_batch_preview_index, previewIndex + 1),
                    modifier = Modifier.fillMaxWidth().heightIn(max = RekapSize.PreviewMaxHeight),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
        state.items.forEachIndexed { index, item ->
            Row(
                Modifier.fillMaxWidth().background(
                    when (item.result) {
                        BatchResult.Unsupported, BatchResult.Unreadable -> RekapColor.DangerSurface
                        BatchResult.Saved -> RekapColor.SuccessSurface
                        else -> RekapColor.Surface
                    },
                    RekapShape.Panel,
                ).padding(RekapSpacing.Card),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.evidence_batch_item, index + 1), style = MaterialTheme.typography.titleMedium)
                    val status = when {
                        item.result == BatchResult.NoText && item.evidenceKind != null -> R.string.evidence_ai_required
                        item.result == BatchResult.ReadingAi && state.reading?.index == index ->
                            state.reading.kind.processingLabel
                        else -> item.result.label
                    }
                    Text(
                        stringResource(status),
                        style = MaterialTheme.typography.bodySmall,
                        color = when (item.result) {
                            BatchResult.Saved -> RekapColor.Success
                            BatchResult.Unsupported, BatchResult.Unreadable -> RekapColor.Danger
                            BatchResult.NoText, BatchResult.ReadingAi, BatchResult.Unknown, BatchResult.Processing -> RekapColor.Accent
                            BatchResult.Pending -> RekapColor.MutedText
                        },
                    )
                }
                if (showPreview && previewIndex != index) {
                    TextButton(onClick = { previewIndex = index }, modifier = Modifier.heightIn(min = RekapSize.Touch)) {
                        Text(stringResource(R.string.evidence_batch_preview_index, index + 1))
                    }
                }
                if (item.result == BatchResult.Saved) {
                    val draftId = item.draftId
                    if (!draftId.isNullOrBlank()) {
                        TextButton(onClick = { onOpenDraft(draftId) }, modifier = Modifier.heightIn(min = RekapSize.Touch)) {
                            Text(stringResource(R.string.income_open_detail))
                        }
                    }
                }
            }
            if (item.result == BatchResult.NoText) {
                androidx.compose.runtime.key(item.uri, index) {
                    EvidenceAiAction(enabled = !state.busy, knownKind = item.evidenceKind) { kind -> onReadAi(index, kind) }
                }
            }
        }
    }
    if (unknown) {
        InfoPanel(
            title = stringResource(R.string.evidence_batch_unknown),
            body = stringResource(R.string.evidence_batch_unknown_hint),
        )
    }
    if (state.busy) {
        SecondaryAction(
            onClick = onStop,
            enabled = !state.stopping,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(if (state.stopping) R.string.evidence_batch_stopping else R.string.evidence_batch_stop))
        }
        return
    }
    if (pending > 0) {
        InfoPanel(
            title = stringResource(R.string.design_evidence_local_title),
            body = stringResource(R.string.design_evidence_local_body),
        )
        if (demo) Text(stringResource(R.string.design_demo_draft), style = MaterialTheme.typography.bodySmall)
        PrimaryAction(
            onClick = onProcess,
            enabled = previewUri == null || currentPreview != null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.evidence_batch_process))
        }
    }
    if (canOpenDrafts) {
        PrimaryAction(onClick = onBatchDrafts, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.evidence_batch_open_drafts))
        }
    }
    val recoverable = state.items.any {
        it.result == BatchResult.NoText || it.result == BatchResult.Unreadable || it.result == BatchResult.Unsupported
    } || (currentPreview != null && currentPreview.bitmap == null)
    if (recoverable) ManualRecoveryAction(onManual)
    if (!canOpenDrafts || recoverable) {
        SecondaryAction(onClick = onReselect, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.design_evidence_reselect))
        }
    }
}

private val BatchResult.label: Int
    get() = when (this) {
        BatchResult.Pending -> R.string.evidence_batch_pending
        BatchResult.Processing -> R.string.evidence_batch_processing
        BatchResult.Saved -> R.string.evidence_batch_saved
        BatchResult.NoText -> R.string.evidence_no_text
        BatchResult.ReadingAi -> R.string.evidence_ai_processing
        BatchResult.Unsupported -> R.string.evidence_batch_unsupported
        BatchResult.Unreadable -> R.string.evidence_batch_unreadable
        BatchResult.Unknown -> R.string.evidence_batch_unknown
    }
