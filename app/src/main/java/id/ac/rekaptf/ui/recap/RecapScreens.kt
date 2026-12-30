package id.ac.rekaptf.ui.recap

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import id.ac.rekaptf.ui.components.theme.RekapColor
import id.ac.rekaptf.ui.components.theme.RekapShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.rekaptf.R
import id.ac.rekaptf.data.DateRange
import id.ac.rekaptf.data.Period
import id.ac.rekaptf.data.validField
import id.ac.rekaptf.ui.wallet.RecapWalletFilter
import id.ac.rekaptf.data.Recap
import id.ac.rekaptf.data.RecapPdf
import id.ac.rekaptf.data.RekapRepository
import id.ac.rekaptf.data.SavedRecap
import id.ac.rekaptf.data.SnapshotFiles
import id.ac.rekaptf.data.displayDate
import id.ac.rekaptf.data.money
import id.ac.rekaptf.data.parseDate
import id.ac.rekaptf.ui.components.ActionRow
import id.ac.rekaptf.ui.components.DatePickerField
import id.ac.rekaptf.ui.components.DeleteConfirmation
import id.ac.rekaptf.ui.components.EmptyState
import id.ac.rekaptf.ui.components.ErrorText
import id.ac.rekaptf.ui.components.FormPage
import id.ac.rekaptf.ui.components.ForwardGlyph
import id.ac.rekaptf.ui.components.HeroSummary
import id.ac.rekaptf.ui.components.InfoPanel
import id.ac.rekaptf.ui.components.LabeledInput
import id.ac.rekaptf.ui.components.LedgerRule
import id.ac.rekaptf.ui.components.Message
import id.ac.rekaptf.ui.components.PageTitle
import id.ac.rekaptf.ui.components.PrimaryAction
import id.ac.rekaptf.ui.components.Progress
import id.ac.rekaptf.ui.components.ScreenBar
import id.ac.rekaptf.ui.components.SecondaryAction
import id.ac.rekaptf.ui.components.SectionHeader
import id.ac.rekaptf.ui.components.WorkFeedback
import id.ac.rekaptf.ui.components.WorkOutcome
import id.ac.rekaptf.ui.components.WorkOutcomeEffect
import id.ac.rekaptf.ui.components.WorkState
import id.ac.rekaptf.ui.components.WorkViewModel
import id.ac.rekaptf.ui.components.workModel
import id.ac.rekaptf.ui.components.ChipSelector
import id.ac.rekaptf.ui.components.theme.RekapSize
import id.ac.rekaptf.ui.components.theme.RekapSpacing
import id.ac.rekaptf.ui.income.IncomeCard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Identitas permintaan hasil rekap: rekap tersimpan atau periode terpakai, plus sinyal ledger saat dimuat. */
internal data class RecapRequest(
    val savedId: String?,
    val period: DateRange?,
    val ledger: Long,
    val walletId: String = "",
)

private data class DailyTotal(val date: String, val amount: Long)

private data class RecapPresentation(val recap: Recap, val days: List<DailyTotal>)

// Compute the chart once per response. The original row order is used for the list and PDF.
private suspend fun Recap.prepareForDisplay(): RecapPresentation = withContext(Dispatchers.Default) {
    val summary = this@prepareForDisplay
    if (summary.count != summary.items.size) return@withContext RecapPresentation(summary, emptyList())
    val totals = mutableMapOf<String, Long>()
    for (row in summary.items) {
        val previous = totals[row.paidOn]
        if (row.amount <= 0 || (previous == null && parseDate(row.paidOn) == null)) {
            return@withContext RecapPresentation(summary, emptyList())
        }
        totals[row.paidOn] = (previous ?: 0L) + row.amount
    }
    val days = totals.entries
        .sortedWith(compareByDescending<Map.Entry<String, Long>> { it.value }.thenByDescending { it.key })
        .take(3)
        .map { DailyTotal(it.key, it.value) }
    RecapPresentation(summary, days)
}

internal data class RecapExportState(
    val pending: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: Message? = null,
)

internal class RecapExportViewModel : ViewModel() {
    private var selected: Recap? = null
    private var selectedRequest: RecapRequest? = null
    private val status = MutableStateFlow(RecapExportState())
    val state = status.asStateFlow()

    fun prepare(recap: Recap, request: RecapRequest) {
        selected = recap
        selectedRequest = request
        status.value = RecapExportState(pending = true)
    }

    fun abort(@StringRes message: Int) {
        selected = null
        selectedRequest = null
        status.value = RecapExportState(error = Message(message))
    }

    fun receive(uri: Uri?, pdf: RecapPdf, active: () -> Pair<Recap, RecapRequest>?) {
        val recap = selected
        val frozen = selectedRequest
        selected = null
        selectedRequest = null
        if (uri == null) {
            status.value = RecapExportState()
            return
        }
        // Hasil beku hanya boleh ditulis bila identitasnya sama dengan permintaan aktif saat ini.
        if (recap == null) {
            status.value = RecapExportState(error = Message(R.string.work_snapshot_lost_context))
            return
        }
        val current = active()
        if (frozen == null || frozen != current?.second || recap != current.first) {
            status.value = RecapExportState(error = Message(R.string.recap_export_stale))
            return
        }
        status.value = RecapExportState(saving = true)
        viewModelScope.launch {
            status.value = try {
                pdf.save(uri, recap)
                RecapExportState(saved = true)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                RecapExportState(error = Message(R.string.recap_pdf_save_error))
            }
        }
    }
}

private object CreateReportPdf : ActivityResultContracts.CreateDocument("application/pdf") {
    override fun createIntent(context: android.content.Context, input: String): android.content.Intent =
        super.createIntent(context, input).apply {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI,
                    android.provider.DocumentsContract.buildDocumentUri(
                        "com.android.externalstorage.documents", "primary:" + android.os.Environment.DIRECTORY_DOWNLOADS,
                    ))
            }
        }
}

@Composable
internal fun RecapRoute(
    repository: RekapRepository,
    onExpired: () -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onOpenFile: () -> Unit,
    onOpenIncome: (String) -> Unit,
    savedId: String? = null,
) {
    val model = workModel(onExpired)
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val pdf = remember(context) { RecapPdf(context.applicationContext) }
    val export: RecapExportViewModel = viewModel()
    val exportState by export.state.collectAsStateWithLifecycle()
    var initial by remember(savedId) { mutableStateOf<SavedRecap?>(null) }
    var periodKey by rememberSaveable(savedId) { mutableStateOf(Period.MONTH.key) }
    var from by rememberSaveable(savedId) { mutableStateOf(Period.MONTH.range().from) }
    var to by rememberSaveable(savedId) { mutableStateOf(Period.MONTH.range().to) }
    var walletId by rememberSaveable(savedId) { mutableStateOf("") }
    var appliedFrom by rememberSaveable(savedId) { mutableStateOf(from) }
    var appliedTo by rememberSaveable(savedId) { mutableStateOf(to) }
    var revision by rememberSaveable(savedId) { mutableIntStateOf(0) }
    var validation by remember { mutableStateOf(false) }
    val ledger by repository.ledgerRevision.collectAsStateWithLifecycle()
    // Identitas hasil terakhir berbeda dari identitas permintaan yang sedang aktif.
    val request = RecapRequest(
        savedId = savedId,
        period = if (savedId == null) DateRange(appliedFrom, appliedTo) else null,
        ledger = ledger,
        walletId = walletId,
    )
    val loadedRequest = state.tag as? RecapRequest
    // Penyegaran selalu memakai periode yang sudah diterapkan, bukan tanggal sementara.
    val fetch: suspend () -> RecapPresentation = {
        val result = if (savedId == null) repository.recap(requireNotNull(request.period), request.walletId)
        else {
            val filter = repository.savedRecap(savedId)
            initial = filter
            periodKey = filter.period.key
            from = filter.range.from
            to = filter.range.to
            repository.recap(filter.range, request.walletId)
        }
        result.prepareForDisplay()
    }
    val refresh = {
        if (state.value is RecapPresentation && loadedRequest == request) {
            model.refresh(R.string.work_error_recap_refresh, tag = request) { fetch() }
        } else {
            model.load(R.string.work_error_load, tag = request) { fetch() }
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(request, revision) {
        // An existing result can render immediately. Let the transition finish before refreshing it.
        if (savedId == null && loadedRequest == request) {
            lifecycle.withResumed { if (!model.state.value.loading) refresh() }
        } else {
            refresh()
        }
    }
    // Permintaan aktif: ID rekap tersimpan atau periode terpakai, plus revisi ledger terbaru.
    val currentRequest: () -> RecapRequest = {
        RecapRequest(
            savedId = savedId,
            period = if (savedId == null) DateRange(appliedFrom, appliedTo) else null,
            ledger = repository.ledgerRevision.value,
            walletId = walletId,
        )
    }
    // Snapshot status langsung dari model; koleksi UI bisa dijeda selama pemilih berkas terbuka.
    val applied = { savedId != null || (from == appliedFrom && to == appliedTo) }
    val readySnapshot: () -> Pair<Recap, RecapRequest>? = {
        val snapshot = model.state.value
        val loaded = snapshot.tag as? RecapRequest
        val recap = (snapshot.value as? RecapPresentation)?.recap
        val active = currentRequest()
        if (applied() && recap != null && loaded != null && loaded == active && snapshot.error == null && !snapshot.loading) {
            recap to loaded
        } else null
    }
    // Tombol memakai koleksi UI; aksi tetap memakai snapshot langsung di atas.
    val exportReadyNow: () -> Boolean = {
        val loaded = state.tag as? RecapRequest
        applied() && state.value is RecapPresentation && state.error == null && !state.loading && loaded == currentRequest()
    }
    val create = rememberLauncherForActivityResult(CreateReportPdf) { uri ->
        // Pemilih berkas menjeda layar: status model dan revisi dibaca ulang saat penulisan dimulai.
        export.receive(uri, pdf, active = readySnapshot)
    }
    BackHandler(enabled = exportState.saving) {}
    val display = (state.value as? RecapPresentation)?.takeIf { loadedRequest == request }
    val recap = display?.recap
    RecapPage {
        item(key = "controls", contentType = "controls") {
            Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight)) {
                ScreenBar(onBack = onBack, enabled = !exportState.saving) {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PageTitle(stringResource(R.string.work_recap))
                initial?.let { Text(it.name, style = MaterialTheme.typography.titleMedium) }
                RecapWalletFilter(repository, onExpired, walletId, !exportState.saving && !exportState.pending) {
                    walletId = it
                }
                if (savedId == null) {
                    val period = Period.fromKey(periodKey)
                    RangeFields(period, DateRange(from, to), !state.busy, {
                        periodKey = it.key
                        if (it != Period.CUSTOM) {
                            val range = it.range()
                            from = range.from
                            to = range.to
                        }
                        validation = false
                    }) {
                        from = it.from
                        to = it.to
                        validation = false
                    }
                    if (validation) {
                        Text(stringResource(R.string.work_range_error), color = MaterialTheme.colorScheme.error)
                    }
                    PrimaryAction(enabled = !state.busy, modifier = Modifier.fillMaxWidth(), onClick = {
                        validation = !DateRange(from, to).valid
                        if (!validation) {
                            appliedFrom = from
                            appliedTo = to
                            revision++
                        }
                    }) { Text(stringResource(R.string.work_show_recap)) }
                }
                if (!applied()) {
                    Text(stringResource(R.string.recap_apply_first), style = MaterialTheme.typography.bodySmall)
                }
                if (state.loading && recap != null && savedId != null) {
                    Text(
                        stringResource(R.string.recap_refresh_pending),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (recap == null || savedId != null || state.error != null) {
                    WorkFeedback(state, retry = refresh)
                }
            }
        }
        if (display != null) recapSummary(display.recap, onOpenIncome, display.days)
        if (recap != null || exportState.saving || exportState.saved || exportState.error != null || savedId == null) {
            item(key = "actions", contentType = "actions") {
                Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card)) {
                    if (recap != null) {
                        val exportReady = !exportState.pending && !exportState.saving && exportReadyNow()
                        PrimaryAction(enabled = exportReady, modifier = Modifier.fillMaxWidth(), onClick = {
                            // Baca status langsung dari model, bukan dari koleksi UI.
                            val snapshot = readySnapshot()
                            if (snapshot == null) {
                                export.abort(R.string.recap_export_stale)
                            } else if (!export.state.value.pending && !export.state.value.saving) {
                                // Hasil dan identitas permintaannya dibekukan bersama.
                                val (frozen, frozenRequest) = snapshot
                                export.prepare(frozen, frozenRequest)
                                create.launch("RekapTF-${frozen.range.from}-${frozen.range.to}.pdf")
                            }
                        }) { Text(stringResource(R.string.recap_pdf_export)) }
                    }
                    if (exportState.saving) Progress()
                    if (exportState.saved) Text(stringResource(R.string.recap_pdf_saved))
                    exportState.error?.let { ErrorText(it) }
                    if (savedId == null) {
                        ActionRow(
                            label = stringResource(R.string.work_saved_recaps),
                            detail = stringResource(R.string.design_saved_recap_note),
                            enabled = !exportState.saving,
                            onClick = onSaved,
                        )
                        ActionRow(
                            label = stringResource(R.string.work_open_snapshot),
                            detail = stringResource(R.string.design_snapshot_read_only),
                            enabled = !exportState.saving,
                            onClick = onOpenFile,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapPage(content: LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = RekapSize.MaxContentWidth).fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = RekapSpacing.SheetHorizontal,
                vertical = RekapSpacing.SheetVertical,
            ),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
            content = content,
        )
    }
}

@Composable
private fun DailyIncomeBars(days: List<DailyTotal>) {
    if (days.size < 2) return
    Surface(Modifier.fillMaxWidth(), shape = RekapShape.BentoLarge,
        color = RekapColor.Success, contentColor = RekapColor.OnPop) {
        Column(Modifier.padding(RekapSpacing.Card), verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight)) {
            Text(stringResource(R.string.recap_highest_days), style = MaterialTheme.typography.titleMedium)
            days.forEach { (date, amount) ->
                Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro)) {
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(displayDate(date), style = MaterialTheme.typography.bodyMedium)
                        Text(remember(amount) { money(amount) }, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"))
                    }
                    Box(Modifier.fillMaxWidth().height(RekapSpacing.Small)
                        .background(RekapColor.OnPop.copy(alpha = 0.12f), RekapShape.Badge)) {
                        Box(Modifier.fillMaxWidth(amount.toFloat() / days.first().amount)
                            .height(RekapSpacing.Small).background(RekapColor.OnPop, RekapShape.Badge))
                    }
                }
            }
        }
    }
}

private fun LazyListScope.recapSummary(
    recap: Recap,
    onOpenIncome: ((String) -> Unit)? = null,
    days: List<DailyTotal> = emptyList(),
) {
    item(key = "summary", contentType = "summary") {
        Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight)) {
            HeroSummary(
                caption = stringResource(R.string.work_total),
                amount = remember(recap.total) { money(recap.total) },
                supporting = stringResource(R.string.work_count, recap.count),
                footnote = stringResource(
                    R.string.work_range,
                    displayDate(recap.range.from),
                    displayDate(recap.range.to),
                ),
            )
            if (recap.items.isEmpty()) {
                EmptyState(title = stringResource(R.string.work_empty_recap))
            } else {
                if (onOpenIncome != null) DailyIncomeBars(days)
                SectionHeader(stringResource(R.string.design_recap_transactions))
            }
        }
    }
    itemsIndexed(
        items = recap.items,
        key = { index, income ->
            // Snapshot rows have no stable record ID.
            if (onOpenIncome == null || income.id.isEmpty()) "row:$index" else "income:${income.id}"
        },
        contentType = { _, _ -> "income" },
    ) { _, income ->
        val open = onOpenIncome?.takeIf { income.id.isNotEmpty() }
        IncomeCard(income, onClick = if (open == null) null else ({ open(income.id) }))
    }
}

@Composable
internal fun SnapshotRoute(onBack: () -> Unit) {
    val model = workModel(onExpired = {})
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val files = remember(context) { SnapshotFiles(context.applicationContext) }
    var pdfError by rememberSaveable { mutableStateOf(false) }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pdfError = false
            model.load(R.string.work_error_snapshot) { files.open(uri) }
        }
    }
    val openPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pdfError = false
            try {
                val view = Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "application/pdf")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                context.startActivity(view)
            } catch (_: ActivityNotFoundException) {
                pdfError = true
            } catch (_: SecurityException) {
                pdfError = true
            }
        }
    }
    RecapPage {
        item(key = "controls", contentType = "controls") {
            Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight)) {
                ScreenBar(onBack = onBack) {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PageTitle(stringResource(R.string.design_snapshot_title))
                InfoPanel(
                    title = stringResource(R.string.design_snapshot_read_only),
                    body = stringResource(R.string.recap_snapshot_note),
                )
                SecondaryAction(enabled = !state.loading, modifier = Modifier.fillMaxWidth(), onClick = {
                    open.launch(arrayOf("application/json", "application/octet-stream", "text/plain"))
                }) { Text(stringResource(R.string.recap_pdf_open_json)) }
                SecondaryAction(enabled = !state.loading, modifier = Modifier.fillMaxWidth(), onClick = {
                    openPdf.launch(arrayOf("application/pdf"))
                }) { Text(stringResource(R.string.recap_pdf_open)) }
                if (pdfError) ErrorText(Message(R.string.recap_pdf_open_error))
                WorkFeedback(state)
            }
        }
        (state.value as? Recap)?.let { recapSummary(it) }
        item(key = "close-snapshot") {
            SecondaryAction(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.design_snapshot_close))
            }
        }
    }
}

@Composable
internal fun SavedRecapListRoute(
    repository: RekapRepository,
    onExpired: () -> Unit,
    onBack: () -> Unit,
    onEdit: (String?) -> Unit,
    onOpen: ((String) -> Unit)? = null,
) {
    val model = workModel(onExpired)
    val state by model.state.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    val load = { model.load(R.string.work_error_load) { repository.savedRecaps(query) } }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { load() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = RekapSize.MaxContentWidth).fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = RekapSpacing.SheetHorizontal,
                vertical = RekapSpacing.SheetVertical,
            ),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight)) {
                    ScreenBar(onBack = onBack) {
                        Text(
                            stringResource(R.string.app_name),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    PageTitle(stringResource(R.string.work_saved_recaps))
                    InfoPanel(
                        title = stringResource(R.string.work_saved_recaps),
                        body = stringResource(R.string.design_saved_recap_note),
                    )
                    LabeledInput(
                        value = input, onValueChange = { input = it },
                        label = stringResource(R.string.work_recap_search),
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    TextButton(onClick = {
                        val term = input.trim()
                        query = term
                        model.load(R.string.work_error_load) { repository.savedRecaps(term) }
                    }) { Text(stringResource(R.string.search)) }
                    PrimaryAction(onClick = { onEdit(null) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.work_add_recap), Modifier.weight(1f))
                        ForwardGlyph()
                    }
                    WorkFeedback(state, retry = load)
                    @Suppress("UNCHECKED_CAST")
                    val entries = state.value as? List<SavedRecap>
                    if (entries?.isEmpty() == true) {
                        Text(stringResource(if (query.isBlank()) R.string.work_recap_empty else R.string.search_empty))
                    }
                }
            }
            @Suppress("UNCHECKED_CAST")
            val entries = state.value as? List<SavedRecap> ?: emptyList()
            items(entries, key = { it.id }) { saved ->
                Column(Modifier.padding(top = RekapSpacing.Tight)) {
                    Text(saved.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(R.string.work_range, displayDate(saved.range.from), displayDate(saved.range.to)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
                        if (onOpen != null) {
                            TextButton(onClick = { onOpen(saved.id) }) {
                                Text(stringResource(R.string.work_open_recap))
                            }
                        }
                        TextButton(onClick = { onEdit(saved.id) }) {
                            Text(stringResource(R.string.work_edit_recap))
                        }
                    }
                    LedgerRule()
                }
            }
        }
    }
}

private enum class PendingLeave { Back, Open }

@Composable
internal fun SavedRecapEditorRoute(
    repository: RekapRepository,
    id: String?,
    onExpired: () -> Unit,
    onBack: () -> Unit,
    onOpenRecap: (String) -> Unit,
) {
    val model = workModel(onExpired)
    val state by model.state.collectAsStateWithLifecycle()
    var dirty by remember { mutableStateOf(false) }
    var pending by rememberSaveable { mutableStateOf<PendingLeave?>(null) }
    val requestBack = { if (dirty) pending = PendingLeave.Back else onBack() }
    val requestOpen: () -> Unit = { if (dirty) pending = PendingLeave.Open else id?.let(onOpenRecap) }
    val load = {
        if (id == null) model.load(R.string.work_error_load) {
            SavedRecap("", "", Period.MONTH, Period.MONTH.range())
        } else model.load(R.string.work_error_load) { repository.savedRecap(id) }
    }
    LaunchedEffect(id) {
        if (state.value == null && !state.loading) load()
    }
    WorkOutcomeEffect(model) { if (it == WorkOutcome.Back) onBack() }
    BackHandler(enabled = state.busy || dirty) { if (!state.busy) requestBack() }
    FormPage {
        ScreenBar(onBack = requestBack, enabled = !state.busy) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PageTitle(stringResource(if (id == null) R.string.work_add_recap else R.string.work_edit_recap))
        Text(stringResource(R.string.design_saved_recap_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
        WorkFeedback(state, retry = if (state.value == null) load else null)
        (state.value as? SavedRecap)?.let { saved ->
            SavedRecapForm(saved, state, model, repository, requestOpen) { dirty = it }
        }
        pending?.let { action ->
            AlertDialog(
                onDismissRequest = { pending = null },
                title = { Text(stringResource(R.string.design_discard_title)) },
                text = { Text(stringResource(R.string.design_discard_body)) },
                confirmButton = {
                    TextButton(onClick = {
                        pending = null
                        when (action) {
                            PendingLeave.Back -> onBack()
                            PendingLeave.Open -> id?.let(onOpenRecap)
                        }
                    }) {
                        Text(stringResource(R.string.design_discard_action), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pending = null }) {
                        Text(stringResource(R.string.design_discard_stay))
                    }
                },
            )
        }
    }
}

@Composable
private fun SavedRecapForm(
    saved: SavedRecap,
    state: WorkState,
    model: WorkViewModel,
    repository: RekapRepository,
    onOpenRecap: () -> Unit,
    onDirty: (Boolean) -> Unit,
) {
    var name by rememberSaveable(saved.id) { mutableStateOf(saved.name) }
    var periodKey by rememberSaveable(saved.id) { mutableStateOf(saved.period.key) }
    var from by rememberSaveable(saved.id) { mutableStateOf(saved.range.from) }
    var to by rememberSaveable(saved.id) { mutableStateOf(saved.range.to) }
    var error by remember { mutableStateOf<Int?>(null) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    val period = Period.fromKey(periodKey)
    val dirty = name != saved.name || period != saved.period ||
        from != saved.range.from || to != saved.range.to
    LaunchedEffect(dirty) { onDirty(dirty) }
    DisposableEffect(Unit) { onDispose { onDirty(false) } }
    LabeledInput(value = name, onValueChange = { name = it; error = null },
        label = stringResource(R.string.work_recap_name), modifier = Modifier.fillMaxWidth(),
        enabled = !state.busy, singleLine = true)
    RangeFields(period, DateRange(from, to), !state.busy, {
        periodKey = it.key
        if (it != Period.CUSTOM) {
            val range = it.range()
            from = range.from
            to = range.to
        }
        error = null
    }) {
        from = it.from
        to = it.to
        error = null
    }
    error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
    PrimaryAction(enabled = !state.busy, modifier = Modifier.fillMaxWidth(), onClick = {
        error = when {
            name.isBlank() -> R.string.error_entry_name
            !name.trim().validField(120) -> R.string.form_length_error
            !DateRange(from, to).valid -> R.string.work_range_error
            else -> null
        }
        if (error == null) {
            val updated = SavedRecap(saved.id, name.trim(), period, DateRange(from, to))
            model.act(R.string.work_error_save) {
                repository.saveRecap(updated)
                WorkOutcome.Back
            }
        }
    }) { Text(stringResource(R.string.save)) }
    if (saved.id.isNotEmpty()) {
        SecondaryAction(enabled = !state.busy, onClick = { onOpenRecap(saved.id) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.work_open_recap))
        }
        TextButton(enabled = !state.busy, onClick = { confirming = true }) {
            Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
        }
        if (confirming) {
            DeleteConfirmation(onDismiss = { confirming = false }, onConfirm = {
                confirming = false
                model.act(R.string.work_error_save) {
                    repository.deleteRecap(saved.id)
                    WorkOutcome.Back
                }
            })
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun RangeFields(
    period: Period,
    range: DateRange,
    enabled: Boolean,
    onPeriod: (Period) -> Unit,
    onRange: (DateRange) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small), verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
        for (option in Period.entries) {
            FilterChip(
                selected = option == period,
                onClick = { onPeriod(option) },
                enabled = enabled,
                modifier = Modifier.heightIn(min = RekapSize.Touch),
                label = { Text(stringResource(option.label)) },
                shape = RekapShape.Square,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = RekapColor.Ink,
                    selectedContainerColor = RekapColor.Accent,
                    selectedLabelColor = RekapColor.Ink,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = enabled,
                    selected = option == period,
                    borderColor = MaterialTheme.colorScheme.outline,
                    selectedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
        }
    }
    if (period == Period.CUSTOM) {
        DateInput(R.string.work_date_from, range.from, enabled) { onRange(range.copy(from = it)) }
        DateInput(R.string.work_date_to, range.to, enabled) { onRange(range.copy(to = it)) }
    } else {
        var anchor by rememberSaveable(period.key) { mutableStateOf(range.from) }
        val shown = if (parseDate(anchor)?.let(period::range) == range || parseDate(anchor) == null) anchor else range.from
        DateInput(R.string.work_anchor_date, shown, enabled) { value ->
            anchor = value
            val parsed = parseDate(value)
            onRange(if (parsed == null) DateRange(value, value) else period.range(parsed))
        }
    }
}

@Composable
private fun DateInput(label: Int, value: String, enabled: Boolean, onChange: (String) -> Unit) {
    LabeledInput(
        value = value,
        onValueChange = { onChange(it.take(10)) },
        label = stringResource(label),
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
    )
}
