package id.ac.rekaptf.ui.evidence

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import id.ac.rekaptf.ui.components.RekapGlyph
import id.ac.rekaptf.ui.components.RekapIcon
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.rekaptf.BuildConfig
import id.ac.rekaptf.R
import id.ac.rekaptf.data.SupportedEvidenceKind
import id.ac.rekaptf.data.EvidenceReader
import id.ac.rekaptf.data.RekapRepository
import id.ac.rekaptf.ui.components.BadgeTone
import id.ac.rekaptf.ui.components.EmptyState
import id.ac.rekaptf.ui.components.FormPage
import id.ac.rekaptf.ui.components.ForwardGlyph
import id.ac.rekaptf.ui.components.InfoPanel
import id.ac.rekaptf.ui.components.PageTitle
import id.ac.rekaptf.ui.components.PrimaryAction
import id.ac.rekaptf.ui.components.Progress
import id.ac.rekaptf.ui.components.ScreenBar
import id.ac.rekaptf.ui.components.SecondaryAction
import id.ac.rekaptf.ui.components.StatusBadge
import id.ac.rekaptf.ui.components.WorkFeedback
import id.ac.rekaptf.ui.components.WorkOutcome
import id.ac.rekaptf.ui.components.WorkOutcomeEffect
import id.ac.rekaptf.ui.components.workModel
import id.ac.rekaptf.ui.components.theme.RekapColor
import id.ac.rekaptf.ui.components.theme.RekapShape
import id.ac.rekaptf.ui.components.theme.RekapSize
import id.ac.rekaptf.ui.components.theme.RekapSpacing
import kotlinx.coroutines.CancellationException

private data class EvidencePreview(val selection: Int, val bitmap: Bitmap)

@Composable
internal fun EvidenceRoute(
    repository: RekapRepository,
    onExpired: () -> Unit,
    onBack: () -> Unit,
    onManual: () -> Unit,
    consumeReselect: () -> Boolean,
    onBatchDrafts: () -> Unit,
    onDraft: (String) -> Unit,
    /** Buka satu draf siap diperiksa tanpa menutup hasil per gambar. */
    onOpenDraft: (String) -> Unit = {},
) {
    val model = workModel(onExpired)
    val state by model.state.collectAsStateWithLifecycle()
    WorkOutcomeEffect(model) { result -> if (result is WorkOutcome.Draft) onDraft(result.id) }
    val context = LocalContext.current
    val reader = remember(context) { EvidenceReader(context.applicationContext) }
    val batch: EvidenceBatchViewModel = viewModel(factory = viewModelFactory { initializer { EvidenceBatchViewModel() } })
    val batchState by batch.state.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var selection by rememberSaveable { mutableIntStateOf(0) }
    var tooMany by rememberSaveable { mutableStateOf(false) }
    var demo by remember { mutableStateOf<Boolean?>(null) }
    val local = BuildConfig.REKAP_LOCAL_OCR
    val select: (List<Uri>) -> Unit = { picked ->
        val unique = picked.distinct()
        if (unique.size > MaxEvidenceImages) {
            tooMany = true
        } else if (unique.isNotEmpty()) {
            tooMany = false
            model.clearError()
            if (unique.size == 1) {
                batch.setSelection(emptyList())
                selected = unique.single().toString()
            } else if (local) {
                selected = null
                batch.setSelection(unique)
            }
            selection++
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) select(listOf(uri))
    }
    val batchPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MaxEvidenceImages),
        select,
    )
    LaunchedEffect(selected, selection) {
        val currentSelection = selection
        selected?.let { uri ->
            val previous = model.state.value
            if ((previous.value as? EvidencePreview)?.selection == currentSelection || previous.busy) {
                return@LaunchedEffect
            }
            model.load(R.string.work_error_image) { EvidencePreview(currentSelection, reader.preview(Uri.parse(uri))) }
        }
    }
    LaunchedEffect(repository) {
        demo = try {
            repository.isDemo()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }
    }
    BackHandler(enabled = state.busy || batchState.busy) {
        if (batchState.busy) batch.stopAfterCurrent() else model.cancel()
    }
    val chosen = selected
    val preview = (state.value as? EvidencePreview)?.takeIf { it.selection == selection }?.bitmap
    val unsupported = state.error?.text == R.string.evidence_unsupported_error
    val unreadable = state.error?.text == R.string.evidence_ocr_error
    val noText = state.error?.text == R.string.evidence_no_text
    var readingKind by rememberSaveable(selection) { mutableStateOf<SupportedEvidenceKind?>(null) }
    val pickImage = {
        val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        if (local) batchPicker.launch(request) else picker.launch(request)
    }

    LaunchedEffect(Unit) {
        if (consumeReselect()) pickImage()
    }

    FormPage {
        ScreenBar(onBack = onBack, enabled = !state.busy && !batchState.busy) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PageTitle(
            stringResource(
                when {
                    unsupported -> R.string.evidence_unsupported_title
                    unreadable || noText -> R.string.evidence_unreadable_title
                    state.busy -> R.string.work_evidence
                    batchState.started && !batchState.busy -> R.string.evidence_results_title
                    batchState.busy -> R.string.design_evidence_processing
                    selected != null || batchState.items.isNotEmpty() -> R.string.design_evidence_preview
                    else -> R.string.work_evidence
                },
            ),
        )
        if (tooMany) {
            Text(
                stringResource(R.string.evidence_batch_limit_error, MaxEvidenceImages),
                color = MaterialTheme.colorScheme.error,
            )
        }
        when {
            batchState.items.isNotEmpty() -> BatchEvidenceContent(
                state = batchState,
                reader = reader,
                demo = demo == true,
                onReselect = pickImage,
                onManual = onManual,
                onProcess = { batch.process(reader, repository, onExpired) },
                onStop = batch::stopAfterCurrent,
                onReadAi = { index, kind -> batch.process(reader, repository, onExpired, ai = AiSelection(index, kind)) },
                onBatchDrafts = onBatchDrafts,
                onOpenDraft = onOpenDraft,
            )
            noText && chosen != null -> {
                EvidenceAiAction { kind ->
                    readingKind = kind
                    model.act(R.string.evidence_ai_failed) {
                        WorkOutcome.Draft(reader.extractImage(Uri.parse(chosen), repository).id)
                    }
                }
                SecondaryAction(onClick = pickImage, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.evidence_unreadable_reselect))
                }
            }
            unsupported || unreadable -> {
                InfoPanel(
                    title = stringResource(if (unsupported) R.string.work_evidence else R.string.design_evidence_unreadable),
                    body = stringResource(if (unsupported) R.string.evidence_unsupported_error else R.string.evidence_unreadable_body),
                )
                EmptyState(
                    title = stringResource(R.string.evidence_unreadable_tip),
                    actionLabel = stringResource(R.string.evidence_unreadable_reselect),
                    onAction = pickImage,
                )
                SecondaryAction(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.evidence_unreadable_back))
                }
            }
            state.busy -> {
                // OCR dan permintaan AI berjalan dalam satu operasi, jadi status per tahap belum tersedia.
                Progress()
                Text(
                    stringResource(readingKind?.processingLabel ?: R.string.design_evidence_processing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SecondaryAction(onClick = model::cancel, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.work_cancel_process))
                }
            }
            else -> {
                if (chosen == null) {
                    EvidenceChooser(local, pickImage)
                } else {
                    if (preview != null) {
                        val previewImage = remember(preview) { preview.asImageBitmap() }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RekapShape.TransactionCard,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(RekapSize.StrokeHairline, RekapColor.Outline),
                        ) {
                            Column(Modifier.padding(RekapSpacing.Small)) {
                                Image(
                                    bitmap = previewImage,
                                    contentDescription = stringResource(R.string.work_image_preview),
                                    modifier = Modifier.fillMaxWidth().heightIn(max = RekapSize.PreviewMaxHeight),
                                    contentScale = ContentScale.Fit,
                                )
                                Row(
                                    Modifier.fillMaxWidth().padding(top = RekapSpacing.Small),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
                                ) {
                                    Text(
                                        fileLabel(chosen),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                    StatusBadge(stringResource(R.string.design_evidence_single), BadgeTone.Info)
                                }
                            }
                        }
                    } else if (state.loading) {
                        Text(stringResource(R.string.design_evidence_loading))
                    }
                    SecondaryAction(onClick = pickImage, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.design_evidence_reselect))
                    }
                    InfoPanel(
                        title = stringResource(
                            if (local) R.string.design_evidence_local_title else R.string.design_evidence_cloud_title,
                        ),
                        body = stringResource(if (local) R.string.design_evidence_local_body else R.string.work_ocr_baidu_disclosure),
                    )
                    if (demo == true) {
                        Text(
                            stringResource(R.string.design_demo_draft),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    WorkFeedback(state)
                    if (state.error != null && (readingKind != null || state.error?.text == R.string.error_network)) {
                        InfoPanel(title = stringResource(if (readingKind != null) R.string.evidence_ai_failed else R.string.evidence_batch_unknown_hint))
                        SecondaryAction(onClick = onBatchDrafts, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.evidence_batch_open_drafts))
                        }
                    }
                    PrimaryAction(
                        enabled = !state.loading && preview != null,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            readingKind = null
                            val uri = Uri.parse(chosen)
                            model.act(R.string.work_error_image) {
                                WorkOutcome.Draft(reader.extract(uri, repository).id)
                            }
                        },
                    ) {
                        Text(stringResource(R.string.work_process_image), Modifier.weight(1f))
                        ForwardGlyph()
                    }
                }
            }
        }
        if (batchState.items.isEmpty() && state.error != null && !state.busy && !state.loading) {
            ManualRecoveryAction(onManual)
        }
    }
}

@Composable
internal fun ManualRecoveryAction(onManual: () -> Unit) {
    SecondaryAction(onClick = onManual, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.shell_add_income_manual))
    }
}

@Composable
private fun EvidenceChooser(local: Boolean, onPick: () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
    ) {
        for (label in listOf(R.string.evidence_type_receipt, R.string.evidence_type_transfer)) {
            Surface(shape = RekapShape.Badge, color = RekapColor.InfoSurface, contentColor = RekapColor.Ink) {
                Text(
                    stringResource(label),
                    Modifier.padding(horizontal = RekapSpacing.Tight, vertical = RekapSpacing.Small),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
    Surface(Modifier.fillMaxWidth(), shape = RekapShape.Hero, color = RekapColor.Surface) {
        Column(
            Modifier.padding(horizontal = RekapSpacing.Card, vertical = RekapSpacing.Section),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
        ) {
            Text(stringResource(R.string.evidence_gallery_title), style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center)
            Text(
                if (local) stringResource(R.string.evidence_gallery_limit, MaxEvidenceImages)
                else stringResource(R.string.evidence_pick_hint),
                style = MaterialTheme.typography.bodyMedium, color = RekapColor.MutedText,
                textAlign = TextAlign.Center,
            )
            PrimaryAction(onClick = onPick) { Text(stringResource(R.string.design_evidence_select)) }
        }
    }
    if (local) {
        InfoPanel(stringResource(R.string.design_evidence_local_title), stringResource(R.string.design_evidence_local_body))
    }
    PrimaryAction(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.evidence_batch_process))
    }
}

private fun fileLabel(uri: String): String {
    val segment = Uri.parse(uri).lastPathSegment.orEmpty()
    return if (segment.isBlank()) uri else Uri.decode(segment)
}

internal val SupportedEvidenceKind.processingLabel: Int
    get() = when (this) {
        SupportedEvidenceKind.STORE_RECEIPT -> R.string.evidence_ai_receipt_processing
        SupportedEvidenceKind.LIVIN_TRANSFER -> R.string.evidence_ai_livin_processing
    }

/** The selection is local. Only the selected image goes to the vision endpoint. */
@Composable
internal fun EvidenceAiAction(enabled: Boolean = true, onConfirm: (SupportedEvidenceKind) -> Unit) {
    var choosing by rememberSaveable { mutableStateOf(false) }
    var type by rememberSaveable { mutableStateOf<SupportedEvidenceKind?>(null) }
    PrimaryAction(
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        onClick = { type = null; choosing = true },
    ) { Text(stringResource(R.string.evidence_ai_action)) }
    if (choosing && enabled) {
        AlertDialog(
            onDismissRequest = { choosing = false },
            title = { Text(stringResource(R.string.evidence_ai_select)) },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
                ) {
                    Text(stringResource(R.string.evidence_ai_disclosure))
                    for (kind in listOf(SupportedEvidenceKind.STORE_RECEIPT, SupportedEvidenceKind.LIVIN_TRANSFER)) {
                        val label = when (kind) {
                            SupportedEvidenceKind.STORE_RECEIPT -> R.string.evidence_type_receipt
                            SupportedEvidenceKind.LIVIN_TRANSFER -> R.string.evidence_type_transfer
                        }
                        FilterChip(
                            selected = type == kind,
                            onClick = { type = kind },
                            modifier = Modifier.fillMaxWidth().heightIn(min = RekapSize.Touch),
                            leadingIcon = if (type == kind) ({
                                RekapGlyph(RekapIcon.Check, Modifier.size(RekapSize.IconSmall), RekapColor.Accent)
                            }) else null,
                            label = { Text(stringResource(label)) },
                        )
                    }
                }
            },
            confirmButton = {
                PrimaryAction(
                    enabled = type != null,
                    onClick = {
                        val selectedKind = type
                        if (choosing && selectedKind != null) {
                            choosing = false
                            onConfirm(selectedKind)
                        }
                    },
                ) { Text(stringResource(R.string.evidence_ai_action)) }
            },
            dismissButton = {
                TextButton(onClick = { choosing = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}
