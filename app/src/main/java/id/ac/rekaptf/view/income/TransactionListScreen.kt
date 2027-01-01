package id.ac.rekaptf.view.income

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import id.ac.rekaptf.R
import id.ac.rekaptf.modeldata.DateRange
import id.ac.rekaptf.modeldata.Income
import id.ac.rekaptf.modeldata.MandiriSource
import id.ac.rekaptf.modeldata.Period
import id.ac.rekaptf.modeldata.displayDate
import id.ac.rekaptf.modeldata.exactTotal
import id.ac.rekaptf.modeldata.money
import id.ac.rekaptf.modeldata.parseDate
import id.ac.rekaptf.modeldata.today
import id.ac.rekaptf.ui.theme.RekapColor
import id.ac.rekaptf.ui.theme.RekapShape
import id.ac.rekaptf.ui.theme.RekapSize
import id.ac.rekaptf.ui.theme.RekapSpacing
import id.ac.rekaptf.ui.theme.RekapTextSize
import id.ac.rekaptf.view.components.Amount
import id.ac.rekaptf.view.components.DatePickerField
import id.ac.rekaptf.view.components.PrimaryAction
import id.ac.rekaptf.view.components.RekapGlyph
import id.ac.rekaptf.view.components.RekapIcon
import id.ac.rekaptf.viewmodel.WorkState

/** Header akun yang dibagikan rute kerja tanpa mengubah pemanggilan Draf. */
internal data class WorkAccountHeader(
    val business: String,
    val onManage: (() -> Unit)?,
)

internal val LocalWorkAccountHeader = androidx.compose.runtime.compositionLocalOf {
    WorkAccountHeader("", null)
}

@Composable
internal fun TransactionListScreen(
    wallets: List<id.ac.rekaptf.modeldata.Wallet>,
    selectedWallet: String,
    onWallet: (String) -> Unit,
    historyBack: (() -> Unit)?,
    state: WorkState,
    input: String,
    onInput: (String) -> Unit,
    query: String,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    appliedPeriod: Period,
    appliedRange: DateRange?,
    onApplyPeriod: (Period, DateRange) -> Unit,
    onClearPeriod: () -> Unit,
    entries: List<Income>,
    onRetry: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val loading = state.loading || (state.value == null && state.error == null)
    val focus = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var searchOpen by rememberSaveable { mutableStateOf(query.isNotBlank()) }
    var periodOpen by rememberSaveable { mutableStateOf(false) }

    val closeSearch: () -> Unit = {
        focus.clearFocus()
        searchOpen = false
        onClearSearch()
    }
    BackHandler(enabled = searchOpen) { closeSearch() }
    LaunchedEffect(searchOpen) {
        if (searchOpen) focusRequester.requestFocus()
    }

    val searchEmpty = entries.isEmpty() && query.isNotBlank()
    val filterEmpty = entries.isEmpty() && query.isBlank() && (appliedRange != null || selectedWallet.isNotEmpty())
    val defaultEmpty = entries.isEmpty() && query.isBlank() && appliedRange == null && selectedWallet.isEmpty()
    val showSummary = !loading && state.error == null &&
        (entries.isNotEmpty() || defaultEmpty)

    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = RekapSize.MaxContentWidth).fillMaxSize().ledgerViewport(maxHeight)) {
            if (searchOpen) {
                TransactionSearchHeader(
                    input = input,
                    onInput = onInput,
                    onSearch = onSearch,
                    onClear = onClearSearch,
                    onClose = closeSearch,
                    focusRequester = focusRequester,
                )
            } else {
                if (historyBack != null) id.ac.rekaptf.view.components.ScreenBar(historyBack) else TransactionHeader()
                TransactionPageHeader(onSearch = {
                    searchOpen = true
                })
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = RekapSpacing.Page),
            ) {
                Spacer(Modifier.height(if (searchOpen) RekapSpacing.Micro else RekapSpacing.Tight))
                if (wallets.isNotEmpty()) id.ac.rekaptf.view.wallet.WalletChoice(wallets, selectedWallet, !loading, true, onWallet)
                PeriodChip(
                    label = periodChipLabel(appliedPeriod, appliedRange),
                    active = appliedRange != null,
                    enabled = !loading,
                    onClick = { periodOpen = true },
                )
                Spacer(Modifier.height(RekapSpacing.Page))
                when {
                    loading -> TransactionLoading()
                    state.error != null -> TransactionState(
                        icon = RekapIcon.CloudOff,
                        title = stringResource(R.string.transaksi_error_title),
                        body = state.error?.detail?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.transaksi_error_body),
                        containerColor = RekapColor.DangerSurface,
                        contentColor = RekapColor.Danger,
                        actionLabel = stringResource(R.string.retry),
                        actionIcon = RekapIcon.Refresh,
                        onAction = onRetry,
                        modifier = Modifier.weight(1f),
                    )
                    else -> {
                        if (showSummary) {
                            TransactionSummary(
                                label = summaryLabel(appliedPeriod, query, appliedRange),
                                count = entries.size,
                                total = remember(entries) { entries.exactTotal() },
                            )
                            Spacer(Modifier.height(RekapSpacing.Page))
                        }
                        when {
                            entries.isNotEmpty() -> TransactionList(
                                entries = entries,
                                onOpen = onOpen,
                                modifier = Modifier.weight(1f),
                            )
                            searchEmpty -> TransactionState(
                                icon = RekapIcon.SearchOff,
                                title = stringResource(R.string.transaksi_search_empty_title),
                                body = stringResource(R.string.transaksi_search_empty_body),
                                actionLabel = stringResource(R.string.transaksi_clear_search),
                                onAction = closeSearch,
                                modifier = Modifier.weight(1f),
                            )
                            filterEmpty -> TransactionState(
                                icon = RekapIcon.FilterOff,
                                title = stringResource(R.string.transaksi_filter_empty_title),
                                body = stringResource(R.string.transaksi_filter_empty_body),
                                actionLabel = stringResource(R.string.transaksi_reset_filter),
                                onAction = { onWallet(""); onClearPeriod() },
                                modifier = Modifier.weight(1f),
                            )
                            defaultEmpty -> TransactionState(
                                icon = RekapIcon.Receipt,
                                title = stringResource(R.string.transaksi_empty_title),
                                body = stringResource(R.string.transaksi_empty_body),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (periodOpen) {
        TransactionPeriodSheet(
            initialPeriod = appliedPeriod,
            initialRange = appliedRange ?: DateRange("", ""),
            onApply = { option, range ->
                onApplyPeriod(option, range)
                periodOpen = false
            },
            onClear = {
                onClearPeriod()
                periodOpen = false
            },
            onDismiss = { periodOpen = false },
        )
    }
}

@Composable
private fun TransactionHeader() {
    val account = LocalWorkAccountHeader.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                start = RekapSpacing.Page,
                end = RekapSpacing.Page,
                top = RekapSpacing.Page,
                bottom = RekapSpacing.Tight,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        Box(
            Modifier
                .size(RekapSize.IconBadge)
                .background(RekapColor.Accent, RekapShape.Panel),
            contentAlignment = Alignment.Center,
        ) {
            RekapGlyph(RekapIcon.Receipt, Modifier.size(RekapSize.IconMedium), RekapColor.OnPop)
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.TextGap),
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = RekapTextSize.CaptionCompact,
                    lineHeight = RekapTextSize.CaptionCompactLine,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = RekapColor.MutedText,
            )
            if (account.business.isNotBlank()) {
                Text(
                    account.business,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = RekapTextSize.Amount,
                        lineHeight = RekapTextSize.AmountLine,
                    ),
                    color = RekapColor.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        account.onManage?.let { manage ->
            val label = stringResource(R.string.shell_data_account)
            Surface(
                onClick = manage,
                modifier = Modifier
                    .size(RekapSize.Touch)
                    .semantics { contentDescription = label },
                shape = CircleShape,
                color = RekapColor.Panel,
                contentColor = RekapColor.Ink,
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    RekapGlyph(RekapIcon.Account, Modifier.size(RekapSize.IconLarge), RekapColor.Ink)
                }
            }
        }
    }
}

@Composable
private fun TransactionPageHeader(onSearch: () -> Unit) {
    val searchLabel = stringResource(R.string.transaksi_search_open)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = RekapSpacing.Page, end = RekapSpacing.Page, top = RekapSpacing.Micro),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
    ) {
        Text(
            stringResource(R.string.design_income_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = RekapTextSize.Counter,
                lineHeight = RekapTextSize.CounterLine,
            ),
            color = RekapColor.Ink,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Surface(
            onClick = onSearch,
            modifier = Modifier
                .size(RekapSize.Touch)
                .semantics { contentDescription = searchLabel },
            shape = CircleShape,
            color = RekapColor.Panel,
            contentColor = RekapColor.Ink,
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                RekapGlyph(RekapIcon.Search, Modifier.size(RekapSize.IconMedium), RekapColor.Ink)
            }
        }
    }
}

@Composable
private fun TransactionSearchHeader(
    input: String,
    onInput: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
    focusRequester: FocusRequester,
) {
    val closeLabel = stringResource(R.string.transaksi_search_close)
    val clearLabel = stringResource(R.string.transaksi_clear_search)
    val hint = stringResource(R.string.transaksi_search_hint)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                start = RekapSpacing.Page,
                end = RekapSpacing.Page,
                top = RekapSpacing.Page,
                bottom = RekapSpacing.Tight,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
    ) {
        Box(
            Modifier
                .size(RekapSize.Touch)
                .clickable(role = Role.Button, onClick = onClose)
                .semantics { contentDescription = closeLabel },
            contentAlignment = Alignment.Center,
        ) {
            RekapGlyph(RekapIcon.Back, Modifier.size(RekapSize.IconLarge), RekapColor.Ink)
        }
        Surface(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = RekapSize.Touch),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = RekapColor.Ink,
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = RekapSpacing.Tight, end = RekapSpacing.Micro),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = onInput,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .semantics { contentDescription = hint },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = RekapColor.Ink),
                    singleLine = true,
                    cursorBrush = SolidColor(RekapColor.Ink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (input.isEmpty()) {
                                Text(
                                    hint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RekapColor.MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            inner()
                        }
                    },
                )
                if (input.isNotEmpty()) {
                    Box(
                        Modifier
                            .size(RekapSize.CompactTouch)
                            .clickable(role = Role.Button, onClick = onClear)
                            .semantics { contentDescription = clearLabel },
                        contentAlignment = Alignment.Center,
                    ) {
                        RekapGlyph(RekapIcon.Close, Modifier.size(RekapSize.IconSmall), RekapColor.MutedText)
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodChip(
    label: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    val foreground = if (active) RekapColor.OnPop else RekapColor.Ink
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .heightIn(min = RekapSize.Touch)
            .then(
                if (active) Modifier
                else Modifier.border(RekapSize.StrokeHairline, RekapColor.Hairline, shape),
            ),
        shape = shape,
        color = if (active) RekapColor.Accent else RekapColor.Surface,
        contentColor = foreground,
    ) {
        Row(
            Modifier.padding(horizontal = RekapSpacing.Tight, vertical = RekapSpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
        ) {
            RekapGlyph(RekapIcon.Calendar, Modifier.size(RekapSize.IconCompact), foreground)
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = RekapTextSize.CaptionCompact,
                    lineHeight = RekapTextSize.CaptionCompactLine,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            RekapGlyph(RekapIcon.CaretDown, Modifier.size(RekapSize.IconCompact), foreground)
        }
    }
}

@Composable
private fun TransactionSummary(label: String, count: Int, total: Number) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RekapShape.Panel,
        color = RekapColor.Success,
        contentColor = RekapColor.OnPop,
    ) {
        Row(
            Modifier.padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro)) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = RekapTextSize.CaptionCompact, lineHeight = RekapTextSize.CaptionCompactLine),
                    color = RekapColor.OnPop,
                )
                Text(
                    stringResource(R.string.income_list_count, count),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = RekapTextSize.CaptionCompact,
                        lineHeight = RekapTextSize.CaptionCompactLine,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = RekapColor.OnPop,
                )
            }
            Amount(
                remember(total) { money(total) },
                modifier = Modifier.weight(1.5f),
                color = RekapColor.OnPop,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = RekapTextSize.EmptyTitle,
                    lineHeight = RekapTextSize.EmptyTitleLine,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Composable
private fun TransactionList(
    entries: List<Income>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = remember(entries) { entries.groupBy { it.paidOn } }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = RekapSpacing.Section),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
    ) {
        groups.entries.forEachIndexed { groupIndex, (date, items) ->
            item(key = "date-$date") {
                Text(
                    if (date.isBlank()) stringResource(R.string.work_none) else displayDate(date),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = RekapTextSize.CaptionCompact,
                        lineHeight = RekapTextSize.CaptionCompactLine,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = RekapColor.MutedText,
                    modifier = Modifier
                        .padding(
                            top = if (groupIndex == 0) RekapSpacing.Micro else RekapSpacing.Tight,
                            bottom = RekapSpacing.Micro,
                        )
                        .semantics { heading() },
                )
            }
            itemsIndexed(
                items = items,
                key = { _, income -> income.id },
                contentType = { _, _ -> "transaksi" },
            ) { index, income ->
                TransactionRow(
                    income = income,
                    first = index == 0,
                    last = index == items.lastIndex,
                    onClick = { onOpen(income.id) },
                )
            }
        }
    }
}

@Composable
private fun TransactionRow(
    income: Income,
    first: Boolean,
    last: Boolean,
    onClick: () -> Unit,
) {
    val source = when (income.source) {
        MandiriSource -> stringResource(R.string.transaksi_source_livin)
        "Manual" -> stringResource(R.string.transaksi_source_manual)
        else -> income.source
    }
    val title = when {
        income.note.isNotBlank() -> income.note
        income.payerName.isNotBlank() -> income.payerName
        else -> stringResource(R.string.transaksi_row_fallback)
    }
    val subtitle = when {
        income.walletName.isNotBlank() -> income.walletName
        income.note.isNotBlank() && income.payerName.isNotBlank() -> income.payerName
        else -> source
    }
    val icon = if (income.source == "Manual") RekapIcon.Payment else RekapIcon.Receipt
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { role = Role.Button },
        shape = transactionRowShape(first, last),
        color = RekapColor.Panel,
        contentColor = RekapColor.Ink,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = RekapSize.TransactionRow)
                .padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            Box(
                Modifier
                    .size(RekapSize.IconBadge)
                    .background(if (icon == RekapIcon.Payment) RekapColor.Success else RekapColor.Sky, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                RekapGlyph(icon, Modifier.size(RekapSize.IconSmall), RekapColor.OnPop)
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = RekapColor.MutedText)
            }
            Amount(
                if (income.amount > 0) remember(income.amount) { money(income.amount) } else stringResource(R.string.design_income_no_amount),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun TransactionLoading() {
    val outer = dimensionResource(R.dimen.radius_panel)
    val inner = dimensionResource(R.dimen.radius_square)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RekapShape.Panel,
            color = RekapColor.Panel,
            contentColor = RekapColor.Ink,
        ) {
            Row(
                Modifier.padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.Tight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(RekapSize.Indicator),
                    color = RekapColor.Ink,
                    strokeWidth = RekapSize.ProgressStroke,
                )
                Text(
                    stringResource(R.string.transaksi_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RekapColor.MutedText,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro)) {
            repeat(4) { index ->
                val shape = when (index) {
                    0 -> RoundedCornerShape(
                        topStart = outer,
                        topEnd = outer,
                        bottomStart = inner,
                        bottomEnd = inner,
                    )
                    3 -> RoundedCornerShape(
                        topStart = inner,
                        topEnd = inner,
                        bottomStart = outer,
                        bottomEnd = outer,
                    )
                    else -> RoundedCornerShape(inner)
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(RekapSize.TransactionRow)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape),
                )
            }
        }
    }
}

@Composable
private fun TransactionState(
    icon: RekapIcon,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    containerColor: Color = RekapColor.InfoSurface,
    contentColor: Color = RekapColor.Ink,
    actionLabel: String? = null,
    actionIcon: RekapIcon? = null,
    onAction: (() -> Unit)? = null,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.PageVertical),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            Box(
                Modifier
                    .size(RekapSize.IconEmpty)
                    .background(containerColor, RekapShape.Hero),
                contentAlignment = Alignment.Center,
            ) {
                RekapGlyph(icon, Modifier.size(RekapSize.IconHero), contentColor)
            }
            Text(
                title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = RekapTextSize.EmptyTitle,
                    lineHeight = RekapTextSize.EmptyTitleLine,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = RekapColor.Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = RekapTextSize.BodyCompact, lineHeight = RekapTextSize.BodyCompactLine),
                color = RekapColor.MutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = RekapSize.EmptyTextMaxWidth),
            )
            if (actionLabel != null && onAction != null) {
                Surface(
                    onClick = onAction,
                    modifier = Modifier.heightIn(min = RekapSize.Touch),
                    shape = CircleShape,
                    color = RekapColor.InfoSurface,
                    contentColor = RekapColor.Ink,
                ) {
                    Row(
                        Modifier.padding(horizontal = RekapSpacing.Section, vertical = RekapSpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
                    ) {
                        actionIcon?.let {
                            RekapGlyph(it, Modifier.size(RekapSize.IconSmall), RekapColor.Ink)
                        }
                        Text(
                            actionLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = RekapTextSize.BodyCompact,
                                lineHeight = RekapTextSize.BodyCompactLine,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionPeriodSheet(
    initialPeriod: Period,
    initialRange: DateRange,
    onApply: (Period, DateRange) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    // Pilihan sementara hanya hidup di sheet; filter aktif tetap milik route.
    var all by rememberSaveable {
        mutableStateOf(initialRange.from.isBlank() && initialRange.to.isBlank())
    }
    var periodKey by rememberSaveable { mutableStateOf(initialPeriod.key) }
    var from by rememberSaveable { mutableStateOf(initialRange.from) }
    var to by rememberSaveable { mutableStateOf(initialRange.to) }
    val period = Period.fromKey(periodKey)
    val range = DateRange(from, to)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RekapColor.Background,
        contentColor = RekapColor.Ink,
        shape = RekapShape.SheetTop,
        dragHandle = { BottomSheetDefaults.DragHandle(color = RekapColor.Hairline) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RekapSpacing.Page)
                .padding(bottom = RekapSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Page),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
            ) {
                Text(
                    stringResource(R.string.transaksi_period_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = RekapTextSize.EmptyTitle,
                        lineHeight = RekapTextSize.EmptyTitleLine,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.weight(1f),
                )
                val closeLabel = stringResource(R.string.transaksi_period_close)
                Box(
                    Modifier
                        .size(RekapSize.Touch)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .semantics { contentDescription = closeLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    RekapGlyph(RekapIcon.Close, Modifier.size(RekapSize.IconLarge), RekapColor.Ink)
                }
            }
            Column(
                Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
            ) {
                PeriodOption(
                    label = stringResource(R.string.transaksi_period_all),
                    selected = all,
                    onClick = onClear,
                )
                Period.entries.forEach { option ->
                    PeriodOption(
                        label = periodOptionLabel(option),
                        selected = !all && option == period,
                        onClick = {
                            all = false
                            periodKey = option.key
                            if (option != Period.CUSTOM) {
                                val next = option.range(today())
                                from = next.from
                                to = next.to
                            }
                        },
                    )
                }
            }
            if (!all && period == Period.CUSTOM) {
                Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
                    DatePickerField(
                        label = stringResource(R.string.work_date_from),
                        value = from,
                        enabled = true,
                    ) { from = it }
                    DatePickerField(
                        label = stringResource(R.string.work_date_to),
                        value = to,
                        enabled = true,
                    ) { to = it }
                }
            }
            PrimaryAction(
                onClick = { onApply(period, range) },
                enabled = !all && range.valid,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.transaksi_period_apply), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PeriodOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = RekapSize.Touch)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .background(
                if (selected) RekapColor.InfoSurface else RekapColor.Panel,
                RekapShape.Panel,
            )
            .padding(horizontal = RekapSpacing.Tight, vertical = RekapSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = RekapTextSize.BodyCompact, lineHeight = RekapTextSize.BodyCompactLine),
            color = RekapColor.Ink,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            RekapGlyph(RekapIcon.Check, Modifier.size(RekapSize.IconSmall), RekapColor.Ink)
        }
    }
}

@Composable
private fun periodChipLabel(period: Period, applied: DateRange?): String = when {
    applied == null -> stringResource(R.string.transaksi_period_all)
    period == Period.DAY -> if (applied == Period.DAY.range(today())) {
        stringResource(R.string.transaksi_period_today)
    } else {
        stringResource(R.string.period_day)
    }
    period == Period.WEEK -> if (applied == Period.WEEK.range(today())) {
        stringResource(R.string.transaksi_period_week)
    } else {
        stringResource(R.string.period_week)
    }
    period == Period.MONTH -> if (applied == Period.MONTH.range(today())) {
        stringResource(R.string.transaksi_period_month)
    } else {
        stringResource(R.string.period_month)
    }
    else -> stringResource(R.string.transaksi_period_custom)
}

@Composable
private fun summaryLabel(period: Period, query: String, applied: DateRange?): String = when {
    query.isNotBlank() -> stringResource(R.string.transaksi_summary_search)
    applied == null -> stringResource(R.string.transaksi_summary_all)
    period == Period.DAY && applied == Period.DAY.range(today()) ->
        stringResource(R.string.transaksi_summary_today)
    period == Period.WEEK && applied == Period.WEEK.range(today()) ->
        stringResource(R.string.transaksi_summary_week)
    period == Period.MONTH && applied == Period.MONTH.range(today()) ->
        stringResource(R.string.transaksi_summary_month)
    else -> stringResource(R.string.transaksi_summary_period)
}

@Composable
private fun periodOptionLabel(period: Period): String = when (period) {
    Period.DAY -> stringResource(R.string.transaksi_period_today)
    Period.WEEK -> stringResource(R.string.transaksi_period_week)
    Period.MONTH -> stringResource(R.string.transaksi_period_month)
    Period.CUSTOM -> stringResource(R.string.transaksi_period_custom)
}

@Composable
private fun transactionRowShape(first: Boolean, last: Boolean): RoundedCornerShape {
    val outer = dimensionResource(R.dimen.radius_panel)
    val inner = dimensionResource(R.dimen.radius_square)
    return RoundedCornerShape(
        topStart = if (first) outer else inner,
        topEnd = if (first) outer else inner,
        bottomStart = if (last) outer else inner,
        bottomEnd = if (last) outer else inner,
    )
}
