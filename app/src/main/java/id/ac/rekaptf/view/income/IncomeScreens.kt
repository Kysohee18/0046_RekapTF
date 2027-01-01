package id.ac.rekaptf.view.income

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.ac.rekaptf.R
import id.ac.rekaptf.modeldata.DateRange
import id.ac.rekaptf.modeldata.Directory
import id.ac.rekaptf.modeldata.DirectoryEntry
import id.ac.rekaptf.modeldata.Income
import id.ac.rekaptf.modeldata.Period
import id.ac.rekaptf.modeldata.Wallet
import id.ac.rekaptf.modeldata.displayDate
import id.ac.rekaptf.modeldata.forWallet
import id.ac.rekaptf.modeldata.money
import id.ac.rekaptf.modeldata.parseDate
import id.ac.rekaptf.modeldata.receiver
import id.ac.rekaptf.modeldata.rupiahDigits
import id.ac.rekaptf.modeldata.validAmount
import id.ac.rekaptf.modeldata.validField
import id.ac.rekaptf.repository.RekapRepository
import id.ac.rekaptf.service.ApiError
import id.ac.rekaptf.ui.theme.RekapColor
import id.ac.rekaptf.ui.theme.RekapShape
import id.ac.rekaptf.ui.theme.RekapSpacing
import id.ac.rekaptf.view.components.Amount
import id.ac.rekaptf.view.components.BadgeTone
import id.ac.rekaptf.view.components.ChoiceField
import id.ac.rekaptf.view.components.DatePickerField
import id.ac.rekaptf.view.components.DeleteConfirmation
import id.ac.rekaptf.view.components.FormPage
import id.ac.rekaptf.view.components.ForwardGlyph
import id.ac.rekaptf.view.components.InfoPanel
import id.ac.rekaptf.view.components.LabeledInput
import id.ac.rekaptf.view.components.LedgerRow
import id.ac.rekaptf.view.components.MetaRow
import id.ac.rekaptf.view.components.PageTitle
import id.ac.rekaptf.view.components.PrimaryAction
import id.ac.rekaptf.view.components.ScreenBar
import id.ac.rekaptf.view.components.SecondaryAction
import id.ac.rekaptf.view.components.SectionHeader
import id.ac.rekaptf.view.components.StatusBadge
import id.ac.rekaptf.view.components.WorkFeedback
import id.ac.rekaptf.view.components.WorkOutcomeEffect
import id.ac.rekaptf.view.components.tabContentOnResume
import id.ac.rekaptf.view.components.workModel
import id.ac.rekaptf.view.evidence.ManualRecoveryAction
import id.ac.rekaptf.view.wallet.WalletChoice
import id.ac.rekaptf.viewmodel.WorkOutcome
import id.ac.rekaptf.viewmodel.WorkState
import id.ac.rekaptf.viewmodel.WorkViewModel

private data class LedgerList(val rows: List<Income>, val wallets: List<Wallet>)

@Composable
internal fun IncomeListRoute(
    repository: RekapRepository,
    drafts: Boolean,
    onExpired: () -> Unit,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    businessName: String = "",
    onManage: (() -> Unit)? = null,
    initialWallet: String = "",
) {
    val model = workModel(onExpired)
    var wallet by rememberSaveable(initialWallet) { mutableStateOf(initialWallet) }
    var input by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(DraftFilter.All) }
    // Filter periode untuk transaksi; draf tidak memfilter tanggal.
    var appliedPeriodKey by rememberSaveable { mutableStateOf(Period.CUSTOM.key) }
    var appliedFrom by rememberSaveable { mutableStateOf("") }
    var appliedTo by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val appliedRange: () -> DateRange? = {
        if (!drafts && appliedFrom.isNotBlank() && appliedTo.isNotBlank() && DateRange(appliedFrom, appliedTo).valid) {
            DateRange(appliedFrom, appliedTo)
        } else {
            null
        }
    }
    val load = {
        val term = query
        val range = appliedRange()
        val key = Triple(term, range, repository.ledgerRevision.value)
        model.loadTab(R.string.work_error_load, key) {
            val rows = repository.listIncome(drafts, term, range)
            val wallets = if (drafts) emptyList() else repository.wallets()
            val names = wallets.associate { it.id to it.name }
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                LedgerList(if (drafts) rows else rows.filter { it.type != "expense" }
                    .map { it.copy(walletName = names[it.walletId].orEmpty()) }, wallets)
            }
        }
    }
    val search = {
        focus.clearFocus()
        query = input.trim()
        load()
    }
    val state = model.tabContentOnResume(load)
    val data = state.value as? LedgerList
    val entries = remember(data, wallet) { data?.rows.orEmpty().forWallet(wallet) }
    if (drafts) {
        DraftListScreen(
            business = businessName,
            state = state,
            input = input,
            onInput = { input = it },
            query = query,
            onSearch = search,
            onClearSearch = {
                val hadQuery = query.isNotEmpty()
                input = ""
                query = ""
                if (hadQuery) load()
            },
            filter = filter,
            onFilter = { filter = it },
            entries = entries,
            onRetry = load,
            onOpen = onOpen,
            onManage = onManage,
        )
        return
    }

    TransactionListScreen(
        wallets = data?.wallets.orEmpty(),
        selectedWallet = wallet,
        onWallet = { wallet = it },
        historyBack = if (initialWallet.isEmpty()) null else onBack,
        state = state,
        input = input,
        onInput = { input = it },
        query = query,
        onSearch = search,
        onClearSearch = {
            val hadQuery = query.isNotEmpty()
            input = ""
            query = ""
            if (hadQuery) load()
        },
        appliedPeriod = Period.fromKey(appliedPeriodKey),
        appliedRange = appliedRange(),
        onApplyPeriod = { option, range ->
            appliedPeriodKey = option.key
            appliedFrom = range.from
            appliedTo = range.to
            load()
        },
        onClearPeriod = {
            appliedPeriodKey = Period.CUSTOM.key
            appliedFrom = ""
            appliedTo = ""
            load()
        },
        entries = entries,
        onRetry = load,
        onOpen = onOpen,
    )
}

@Composable
internal fun IncomeCard(income: Income, draft: Boolean = false, onClick: (() -> Unit)? = null) {
    val confirmed = income.status == "converted"
    val date = if (income.paidOn.isBlank()) {
        stringResource(R.string.design_income_no_amount_date)
    } else {
        displayDate(income.paidOn)
    }
    LedgerRow(
        title = income.payerName.ifBlank { stringResource(R.string.design_income_no_payer) },
        amount = if (income.amount > 0) remember(income.amount) { money(income.amount) } else stringResource(R.string.design_income_no_amount),
        meta = date,
        status = when {
            confirmed -> stringResource(R.string.design_income_confirmed)
            draft -> stringResource(R.string.design_draft_outside_total)
            else -> null
        },
        statusColor = if (confirmed) RekapColor.Success else RekapColor.Pink,
        onClick = onClick,
    )
}

private object UnavailableDraft

private data class IncomeEditorData(
    val income: Income,
    val categories: List<DirectoryEntry>,
    val payers: List<DirectoryEntry>,
    val wallets: List<Wallet>,
)

@Composable
internal fun IncomeEditorRoute(
    repository: RekapRepository,
    drafts: Boolean,
    id: String,
    onExpired: () -> Unit,
    onBack: () -> Unit,
    creatingManual: Boolean = false,
    onManual: () -> Unit,
    onReselect: () -> Unit,
    onDeleted: () -> Unit,
    onConfirmed: (String) -> Unit,
) {
    val model = workModel(onExpired)
    val state by model.state.collectAsStateWithLifecycle()
    var editing by rememberSaveable(id) { mutableStateOf(false) }
    val leave = { if (editing) editing = false else onBack() }
    val load = {
        model.load(R.string.work_error_load) {
            val income = try {
                if (creatingManual) Income(source = "Manual") else repository.getIncome(drafts, id)
            } catch (error: ApiError) {
                if (drafts && error.status == 404) return@load UnavailableDraft
                throw error
            }
            IncomeEditorData(
                income,
                repository.list(Directory.Categories),
                repository.list(Directory.Payers),
                repository.wallets(),
            )
        }
    }
    LaunchedEffect(id, drafts) {
        if (state.value == null && !state.loading) load()
    }
    var deleted by remember { mutableStateOf(false) }
    WorkOutcomeEffect(model) { result ->
        when (result) {
            is WorkOutcome.Confirmed -> onConfirmed(result.id)
            WorkOutcome.Back -> if (deleted) onDeleted() else onBack()
            is WorkOutcome.Draft -> Unit
        }
    }
    BackHandler(enabled = state.busy || editing) { if (!state.busy) leave() }
    FormPage {
        val data = state.value as? IncomeEditorData
        val missing = drafts && (state.value === UnavailableDraft || (data != null && state.error?.httpStatus == 404))
        if (data != null && (drafts || editing || creatingManual) && !missing) {
            IncomeForm(data, drafts, state, model, repository, creatingManual = creatingManual, onBack = leave)
        } else {
            ScreenBar(onBack = leave, enabled = !state.busy) {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PageTitle(stringResource(if (drafts) R.string.design_draft_review else R.string.design_income_detail))
            if (missing) {
                InfoPanel(title = stringResource(R.string.draft_missing_title),
                    body = stringResource(R.string.draft_missing_body))
                SecondaryAction(onClick = load, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.retry))
                }
            } else {
                WorkFeedback(state, retry = if (data == null) load else null)
            }
            if (missing) {
                PrimaryAction(onClick = onReselect, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.evidence_unreadable_reselect))
                }
                ManualRecoveryAction(onManual)
            } else if (data != null) {
                IncomeDetails(data, state.busy, onEdit = { editing = true }) {
                    deleted = true
                    model.act(R.string.work_error_save) {
                        repository.deleteIncome(drafts = false, id = data.income.id)
                        WorkOutcome.Back
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomeDetails(data: IncomeEditorData, busy: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    val item = data.income
    var confirming by rememberSaveable(item.id) { mutableStateOf(false) }
    val payer = data.payers.firstOrNull { it.id == item.payerId }?.name ?: item.payerName
    val category = data.categories.firstOrNull { it.id == item.categoryId }?.name.orEmpty()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RekapShape.Hero,
        color = RekapColor.Success,
        contentColor = RekapColor.OnPop,
    ) {
        Column(Modifier.padding(RekapSpacing.Section), verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
            Text(stringResource(R.string.design_income_confirmed), style = MaterialTheme.typography.labelLarge)
            Amount(money(item.amount), style = MaterialTheme.typography.displaySmall, color = RekapColor.OnPop)
            Text(
                if (item.paidOn.isBlank()) stringResource(R.string.design_income_no_amount_date)
                else displayDate(item.paidOn),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
    Surface(Modifier.fillMaxWidth(), shape = RekapShape.BentoLarge, color = RekapColor.Surface) {
        Column(Modifier.padding(RekapSpacing.Card)) {
            MetaRow(stringResource(R.string.wallet_label), data.wallets.find { it.id == item.walletId }?.name.orEmpty())
            MetaRow(stringResource(R.string.work_category), category)
            MetaRow(stringResource(R.string.work_payer), payer)
            MetaRow(stringResource(R.string.work_reference), item.reference)
            MetaRow(stringResource(R.string.work_note), item.note)
            MetaRow(stringResource(R.string.income_id_label), item.id)
        }
    }
    if (item.source == "Manual") {
        MetaRow(stringResource(R.string.income_source_label), item.source)
    } else {
        InfoPanel(title = item.source, body = stringResource(R.string.income_source_note))
    }
    PrimaryAction(onClick = onEdit, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.design_income_edit), Modifier.weight(1f))
        ForwardGlyph()
    }
    SecondaryAction(onClick = { confirming = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.design_income_delete_action), color = MaterialTheme.colorScheme.error)
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.design_income_delete_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
                    if (payer.isNotBlank()) Text(payer, style = MaterialTheme.typography.titleMedium)
                    Text(money(item.amount), style = MaterialTheme.typography.titleLarge)
                    Text(displayDate(item.paidOn))
                    Text(stringResource(R.string.design_income_delete_effect))
                }
            },
            confirmButton = {
                Button(
                    onClick = { confirming = false; onDelete() },
                    colors = ButtonDefaults.buttonColors(containerColor = RekapColor.Delete, contentColor = RekapColor.OnPop),
                ) {
                    Text(stringResource(R.string.design_income_delete_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.design_income_delete_cancel)) }
            },
        )
    }
}

@Composable
private fun IncomeAmountField(amount: String, enabled: Boolean, invalid: Boolean, onChange: (String) -> Unit) {
    val ink = if (invalid) RekapColor.Danger else RekapColor.OnPop
    TextField(
        value = amount,
        visualTransformation = RupiahTransformation,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.work_amount)) },
        prefix = {
            Text(stringResource(R.string.income_currency_prefix), Modifier.padding(end = RekapSpacing.Micro),
                style = MaterialTheme.typography.titleLarge)
        },
        textStyle = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
        singleLine = true,
        enabled = enabled,
        isError = invalid,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RekapShape.BentoLarge,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = RekapColor.Accent, unfocusedContainerColor = RekapColor.Accent,
            disabledContainerColor = RekapColor.InfoSurface, errorContainerColor = RekapColor.DangerSurface,
            focusedLabelColor = ink, unfocusedLabelColor = ink, errorLabelColor = ink,
            focusedTextColor = ink, unfocusedTextColor = ink, errorTextColor = ink,
            focusedPrefixColor = ink, unfocusedPrefixColor = ink, errorPrefixColor = ink,
            cursorColor = ink, errorCursorColor = ink,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent, errorIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun IncomeForm(
    data: IncomeEditorData,
    drafts: Boolean,
    state: WorkState,
    model: WorkViewModel,
    repository: RekapRepository,
    creatingManual: Boolean = false,
    onBack: () -> Unit,
) {
    val item = data.income
    val manualRequestId = rememberSaveable(item.id) {
        if (creatingManual) java.util.UUID.randomUUID().toString().replace("-", "") else ""
    }
    var amount by rememberSaveable(item.id) { mutableStateOf(item.amount.takeIf { it != 0L }?.toString().orEmpty()) }
    var date by rememberSaveable(item.id) { mutableStateOf(item.paidOn) }
    var payerName by rememberSaveable(item.id) { mutableStateOf(item.payerName) }
    var reference by rememberSaveable(item.id) { mutableStateOf(item.reference) }
    var note by rememberSaveable(item.id) { mutableStateOf(item.note) }
    val originalWallet = data.wallets.receiver(item.walletId, creatingManual || (drafts && item.status != "converted"))
    var wallet by rememberSaveable(item.id) { mutableStateOf(originalWallet) }
    val choices = data.wallets.filter { !it.archived || (it.id == originalWallet && wallet == originalWallet) }
    var category by rememberSaveable(item.id) { mutableStateOf(item.categoryId) }
    var payer by rememberSaveable(item.id) { mutableStateOf(item.payerId) }
    var error by remember { mutableStateOf<Int?>(null) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    var discarding by rememberSaveable(item.id) { mutableStateOf(false) }
    val converted = drafts && item.status == "converted"
    val enabled = !state.busy && !converted
    val initialAmount = item.amount.takeIf { it != 0L }?.toString().orEmpty()
    val dirty = !converted && (amount != initialAmount || date != item.paidOn || payerName != item.payerName ||
        reference != item.reference || note != item.note || category != item.categoryId || payer != item.payerId || wallet != originalWallet)
    val requestBack = { if (dirty) discarding = true else onBack() }
    BackHandler(enabled = dirty && !state.busy, onBack = requestBack)
    ScreenBar(onBack = requestBack, enabled = !state.busy, unsavedChanges = dirty) {
        if (dirty) {
            Text(
                stringResource(R.string.form_unsaved_hint),
                style = MaterialTheme.typography.labelSmall,
                color = RekapColor.MutedText,
            )
        }
    }
    PageTitle(stringResource(
        when {
            creatingManual -> R.string.manual_income_title
            drafts -> R.string.design_draft_review
            else -> R.string.design_income_edit
        },
    ))
    WorkFeedback(state)
    if (discarding) {
        AlertDialog(
            onDismissRequest = { discarding = false },
            title = { Text(stringResource(R.string.design_discard_title)) },
            text = { Text(stringResource(R.string.design_discard_body)) },
            confirmButton = {
                TextButton(onClick = { discarding = false; onBack() }) {
                    Text(stringResource(R.string.design_discard_action), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { discarding = false }) { Text(stringResource(R.string.design_discard_stay)) }
            },
        )
    }
    if (drafts) {
        InfoPanel(
            title = stringResource(when {
                converted -> R.string.design_income_confirmed
                validAmount(amount, allowMissing = false) == null || parseDate(date) == null ->
                    R.string.draft_partial_title
                else -> R.string.design_draft_outside_total
            }),
            body = stringResource(if (converted) R.string.work_converted_notice else R.string.draft_review_hint),
        )
    }
    val review = drafts && !converted
    val needsAmount = review && validAmount(amount, allowMissing = false) == null
    val needsDate = review && parseDate(date) == null
    IncomeAmountField(
        amount = amount,
        enabled = enabled,
        invalid = needsAmount || error == R.string.work_invalid_amount,
        onChange = {
            val digits = rupiahDigits(it)
            amount = digits ?: it.take(49)
            error = if (digits == null) R.string.work_invalid_amount else null
        },
    )
    if (needsAmount) {
        Text(stringResource(if (amount.isEmpty()) R.string.draft_missing_amount else R.string.work_invalid_amount),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
    DatePickerField(
        label = stringResource(R.string.work_paid_on),
        value = date,
        enabled = enabled,
        allowClear = drafts,
    ) { date = it; error = null }
    if (needsDate) {
        Text(stringResource(R.string.draft_missing_date),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
    SectionHeader(stringResource(R.string.form_section_links))
    WalletChoice(choices, wallet, enabled, false) { wallet = it; error = null }
    LinkedChoice(R.string.work_category, category, data.categories, enabled) { category = it }
    LinkedChoice(R.string.work_payer, payer, data.payers, enabled) { payer = it }
    LabeledInput(
        value = payerName,
        onValueChange = { payerName = it; error = null },
        supportingText = if (review && payerName.isBlank() && payer.isEmpty()) {
            { Text(stringResource(R.string.draft_optional_payer)) }
        } else null,
        label = stringResource(R.string.work_payer_name),
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
    )
    SectionHeader(stringResource(R.string.form_section_note))
    LabeledInput(
        value = reference,
        onValueChange = { reference = it; error = null },
        supportingText = if (review && reference.isBlank()) {
            { Text(stringResource(R.string.draft_optional_reference)) }
        } else null,
        label = stringResource(R.string.work_reference),
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
    )
    LabeledInput(
        value = note,
        onValueChange = { note = it },
        label = stringResource(R.string.work_note),
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
        enabled = enabled,
    )
    error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }

    fun fields(confirm: Boolean): Income? {
        val parsedAmount = validAmount(amount, allowMissing = drafts && !confirm)
        if ((category.isNotBlank() && data.categories.none { it.id == category }) ||
            (payer.isNotBlank() && data.payers.none { it.id == payer })) {
            error = R.string.work_unavailable_link
            return null
        }
        if (choices.none { it.id == wallet && wallet.isNotBlank() }) {
            error = R.string.wallet_invalid
            return null
        }
        if (!payerName.validField(120) || !reference.validField(120) || !note.validField(1000)) {
            error = R.string.form_length_error
            return null
        }
        if (parsedAmount == null) {
            error = R.string.work_invalid_amount
            return null
        }
        if ((date.isNotBlank() || confirm || !drafts) && parseDate(date) == null) {
            error = R.string.work_invalid_date
            return null
        }
        return item.copy(
            amount = parsedAmount,
            paidOn = date,
            payerName = payerName,
            reference = reference,
            note = note,
            categoryId = category,
            payerId = payer,
            walletId = wallet,
        )
    }
    if (!converted) {
        if (drafts) {
            PrimaryAction(enabled = enabled && !needsAmount && !needsDate, modifier = Modifier.fillMaxWidth(), onClick = {
                fields(true)?.let { income ->
                    model.act(R.string.work_error_save) { WorkOutcome.Confirmed(repository.confirmDraft(income).id) }
                }
            }) {
                Text(stringResource(R.string.work_confirm_income), Modifier.weight(1f))
                ForwardGlyph()
            }
        }
        val save: () -> Unit = {
            fields(false)?.let { income ->
                model.act(R.string.work_error_save) {
                    if (creatingManual) WorkOutcome.Confirmed(repository.createManualIncome(income, manualRequestId).id)
                    else {
                        repository.saveIncome(drafts, income)
                        WorkOutcome.Back
                    }
                }
            }
        }
        if (drafts) {
            SecondaryAction(onClick = save, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.work_save_draft))
            }
        } else {
            PrimaryAction(onClick = save, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (creatingManual) R.string.manual_income_save else R.string.save), Modifier.weight(1f))
                ForwardGlyph()
            }
        }
    }
    if (drafts && !converted) {
        TextButton(enabled = !state.busy, onClick = { confirming = true }) {
            Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
        }
    }
    if (confirming) {
        DeleteConfirmation(onDismiss = { confirming = false }, onConfirm = {
            confirming = false
            model.act(R.string.work_error_save) {
                repository.deleteIncome(drafts, item.id)
                WorkOutcome.Back
            }
        })
    }
}

@Composable
private fun LinkedChoice(
    label: Int,
    selected: String,
    entries: List<DirectoryEntry>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    val none = stringResource(R.string.work_none)
    val unknown = stringResource(R.string.work_unavailable_link)
    val choices = listOf(DirectoryEntry("", none, "")) + entries
    val current = choices.firstOrNull { it.id == selected }?.name ?: unknown
    ChoiceField(stringResource(label), current, choices, enabled, { it.name }) { onSelect(it.id) }
}
