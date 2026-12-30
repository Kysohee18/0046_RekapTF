package id.ac.rekaptf.ui.income

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import id.ac.rekaptf.R
import id.ac.rekaptf.ui.components.RekapGlyph
import id.ac.rekaptf.ui.components.RekapIcon
import id.ac.rekaptf.data.Income
import id.ac.rekaptf.data.MandiriSource
import id.ac.rekaptf.data.displayDate
import id.ac.rekaptf.data.money
import id.ac.rekaptf.ui.components.WorkState
import id.ac.rekaptf.ui.components.theme.RekapColor
import id.ac.rekaptf.ui.components.theme.RekapShape
import id.ac.rekaptf.ui.components.theme.RekapSize
import id.ac.rekaptf.ui.components.theme.RekapSpacing
import id.ac.rekaptf.ui.components.theme.RekapTextSize

internal enum class DraftFilter { All, NeedsReview }

/**
 * Draf memakai susunan Stitch `draf_*`: header identitas usaha tanpa Back,
 * pencarian pill, filter tersegmen, tanggal per baris, dan baris 80 dp.
 * Varian ini hanya dipakai untuk daftar draf; Transaksi tetap memakai
 * `IncomeListRoute` versi lama.
 */
@Composable
internal fun DraftListScreen(
    business: String,
    state: WorkState,
    input: String,
    onInput: (String) -> Unit,
    query: String,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    filter: DraftFilter,
    onFilter: (DraftFilter) -> Unit,
    entries: List<Income>,
    onRetry: () -> Unit,
    onOpen: (String) -> Unit,
    onManage: (() -> Unit)?,
) {
    val pending = remember(entries) { entries.count { it.status != "converted" } }
    var cachedTotal by rememberSaveable { mutableStateOf<Int?>(null) }
    var cachedPending by rememberSaveable { mutableStateOf<Int?>(null) }
    LaunchedEffect(query, entries) {
        if (query.isBlank() && state.value != null && state.error == null) {
            cachedTotal = entries.size
            cachedPending = pending
        }
    }
    val totalCount = if (query.isBlank()) entries.size else cachedTotal
    val pendingCount = if (query.isBlank()) pending else cachedPending
    val visible = if (filter == DraftFilter.NeedsReview) {
        remember(entries) { entries.filter { it.status != "converted" } }
    } else {
        entries
    }
    val loading = state.loading || (state.value == null && state.error == null)

    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = RekapSize.MaxContentWidth).fillMaxSize().ledgerViewport(maxHeight),
        ) {
            DraftHeader(business, onManage)
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = RekapSpacing.Page),
            ) {
                Text(
                    stringResource(R.string.draf_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = RekapTextSize.Counter,
                        lineHeight = RekapTextSize.CounterLine,
                    ),
                    color = RekapColor.Ink,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(RekapSpacing.Page))
                when {
                    loading -> {
                        DraftLoadingBanner()
                        Spacer(Modifier.height(RekapSpacing.Small))
                        DraftSkeletons()
                    }
                    state.error != null -> Box(
                        Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        DraftErrorState(
                            detail = state.error?.detail,
                            onRetry = onRetry,
                        )
                    }
                    else -> {
                        DraftSearchBar(
                            value = input,
                            onValueChange = onInput,
                            onSearch = onSearch,
                            onClear = onClearSearch,
                        )
                        Spacer(Modifier.height(RekapSpacing.Page))
                        DraftFilterTabs(
                            pending = pendingCount,
                            total = totalCount,
                            showAllCount = filter == DraftFilter.All && query.isBlank(),
                            selected = filter,
                            onSelect = onFilter,
                        )
                        if (filter == DraftFilter.NeedsReview && pending > 0) {
                            Spacer(Modifier.height(RekapSpacing.Page))
                            DraftPendingNotice()
                        }
                        Spacer(Modifier.height(RekapSpacing.Page))
                        when {
                            visible.isNotEmpty() -> DraftList(
                                visible = visible,
                                onOpen = onOpen,
                                modifier = Modifier.weight(1f),
                            )
                            entries.isEmpty() && query.isNotBlank() -> DraftCenteredState(
                                icon = RekapIcon.SearchOff,
                                title = stringResource(R.string.draf_search_empty_title),
                                body = stringResource(R.string.draf_search_empty_body),
                                containerColor = RekapColor.InfoSurface,
                                contentColor = RekapColor.Ink,
                                modifier = Modifier.weight(1f),
                            )
                            entries.isEmpty() -> DraftCenteredState(
                                icon = RekapIcon.Document,
                                title = stringResource(R.string.draf_empty_title),
                                body = stringResource(R.string.draf_empty_body),
                                containerColor = RekapColor.InfoSurface,
                                contentColor = RekapColor.Ink,
                                modifier = Modifier.weight(1f),
                            )
                            query.isNotBlank() -> DraftCenteredState(
                                icon = RekapIcon.SearchOff,
                                title = stringResource(R.string.draf_search_empty_title),
                                body = stringResource(R.string.draf_search_empty_body),
                                containerColor = RekapColor.InfoSurface,
                                contentColor = RekapColor.Ink,
                                modifier = Modifier.weight(1f),
                            )
                            else -> DraftCenteredState(
                                icon = RekapIcon.Document,
                                title = stringResource(R.string.draf_review_empty_title),
                                body = stringResource(R.string.draf_review_empty_body),
                                containerColor = RekapColor.InfoSurface,
                                contentColor = RekapColor.Ink,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Header tab Draf Stitch: logo receipt, RekapTF, nama usaha, ikon akun. */
@Composable
private fun DraftHeader(business: String, onManage: (() -> Unit)?) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = RekapSpacing.Page, end = RekapSpacing.Page, top = RekapSpacing.Page, bottom = RekapSpacing.Tight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        Box(
            Modifier
                .size(RekapSize.IconBadge)
                .background(RekapColor.Pink, RekapShape.Panel),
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
            if (business.isNotBlank()) {
                Text(
                    business,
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
        onManage?.let { manage ->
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
private fun DraftSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
) {
    val hint = stringResource(R.string.draf_search_hint)
    val searchLabel = stringResource(R.string.search)
    val clearLabel = stringResource(R.string.draf_clear_search)
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = RekapSize.Touch),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = RekapColor.Ink,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(end = RekapSpacing.Page),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(RekapSize.Touch)
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onSearch)
                    .semantics { contentDescription = searchLabel },
                contentAlignment = Alignment.Center,
            ) {
                RekapGlyph(RekapIcon.Search, Modifier.size(RekapSize.IconSmall), RekapColor.MutedText)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focused = it.isFocused }
                    .semantics { contentDescription = hint },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = RekapColor.Ink),
                singleLine = true,
                cursorBrush = SolidColor(RekapColor.Ink),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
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
            if (value.isNotEmpty() && focused) {
                Box(
                    Modifier
                        .size(RekapSize.Touch)
                        .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClear)
                        .semantics { contentDescription = clearLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    RekapGlyph(RekapIcon.Close, Modifier.size(RekapSize.IconSmall), RekapColor.MutedText)
                }
            }
        }
    }
}

@Composable
private fun DraftFilterTabs(
    pending: Int?,
    total: Int?,
    showAllCount: Boolean,
    selected: DraftFilter,
    onSelect: (DraftFilter) -> Unit,
) {
    val reviewLabel = if (pending != null) {
        stringResource(R.string.draf_filter_review, pending)
    } else {
        stringResource(R.string.draf_filter_review_plain)
    }
    val allLabel = if (showAllCount && total != null && total > 0) {
        stringResource(R.string.draf_filter_all, total)
    } else {
        stringResource(R.string.draf_filter_all_plain)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(RekapColor.Panel, CircleShape)
            .padding(RekapSpacing.Micro)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
    ) {
        DraftFilterTab(
            selected = selected == DraftFilter.NeedsReview,
            label = reviewLabel,
            onClick = { onSelect(DraftFilter.NeedsReview) },
        )
        DraftFilterTab(
            selected = selected == DraftFilter.All,
            label = allLabel,
            onClick = { onSelect(DraftFilter.All) },
        )
    }
}

@Composable
private fun RowScope.DraftFilterTab(selected: Boolean, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .weight(1f)
            .heightIn(min = RekapSize.Touch)
            .clip(CircleShape)
            .background(if (selected) RekapColor.Pink else Color.Transparent)
            .selectable(selected = selected, role = androidx.compose.ui.semantics.Role.Tab, onClick = onClick)
            .padding(horizontal = RekapSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Micro, Alignment.CenterHorizontally),
    ) {
        if (selected) {
            RekapGlyph(RekapIcon.Check, Modifier.size(RekapSize.IconCompact), RekapColor.OnPop)
        }
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) RekapColor.OnPop else RekapColor.MutedText,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DraftPendingNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RekapShape.TransactionCard,
        color = RekapColor.InfoSurface,
        contentColor = RekapColor.Ink,
    ) {
        Row(
            Modifier.padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            RekapGlyph(RekapIcon.Info, Modifier.size(RekapSize.IconSmall), RekapColor.Ink)
            Text(
                stringResource(R.string.draf_pending_notice),
                style = MaterialTheme.typography.bodySmall,
                color = RekapColor.Ink,
            )
        }
    }
}

@Composable
private fun DraftLoadingBanner() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RekapShape.TransactionCard,
        color = RekapColor.InfoSurface,
        contentColor = RekapColor.Ink,
    ) {
        Row(
            Modifier.padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            RekapGlyph(RekapIcon.Hourglass, Modifier.size(RekapSize.IconSmall), RekapColor.Ink)
            Text(
                stringResource(R.string.draf_loading),
                style = MaterialTheme.typography.labelLarge,
                color = RekapColor.Ink,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

@Composable
private fun DraftSkeletons() {
    val high = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(
        Modifier.fillMaxWidth().clearAndSetSemantics { },
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
    ) {
        DraftSkeletonRow(
            first = true,
            last = false,
            high = high,
            titleWidth = dimensionResource(R.dimen.draft_skeleton_title_first_width),
            metaWidth = dimensionResource(R.dimen.draft_skeleton_meta_first_width),
        )
        DraftSkeletonRow(
            first = false,
            last = false,
            high = high,
            titleWidth = dimensionResource(R.dimen.draft_skeleton_title_mid_width),
            metaWidth = dimensionResource(R.dimen.draft_skeleton_meta_mid_width),
        )
        DraftSkeletonRow(
            first = false,
            last = true,
            high = high,
            titleWidth = dimensionResource(R.dimen.draft_skeleton_title_last_width),
            metaWidth = dimensionResource(R.dimen.draft_skeleton_meta_last_width),
        )
    }
}

@Composable
private fun DraftSkeletonRow(
    first: Boolean,
    last: Boolean,
    high: Color,
    titleWidth: Dp,
    metaWidth: Dp,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = RekapSize.DraftRowTall)
            .background(RekapColor.Panel, draftRowShape(first, last))
            .padding(RekapSpacing.Card),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        Box(
            Modifier
                .size(width = RekapSize.ThumbWidth, height = RekapSize.ThumbHeight)
                .background(high, RekapShape.Panel),
        )
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
        ) {
            Box(
                Modifier.height(dimensionResource(R.dimen.size_skeleton_title_height))
                    .width(titleWidth)
                    .background(high, CircleShape),
            )
            Box(
                Modifier.height(dimensionResource(R.dimen.size_skeleton_meta_height))
                    .width(metaWidth)
                    .background(high, CircleShape),
            )
        }
    }
}

@Composable
private fun DraftErrorState(detail: String?, onRetry: () -> Unit) {
    DraftCenteredState(
        icon = RekapIcon.Alert,
        title = stringResource(R.string.draf_error_title),
        body = detail ?: stringResource(R.string.draf_error_body),
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        spacing = RekapSpacing.Card,
        action = { DraftRetryAction(onRetry) },
    )
}

@Composable
private fun DraftRetryAction(onRetry: () -> Unit) {
    Surface(
        onClick = onRetry,
        shape = RekapShape.Badge,
        color = RekapColor.Accent,
        contentColor = RekapColor.OnPop,
    ) {
        Row(
            Modifier
                .heightIn(min = RekapSize.Touch)
                .padding(horizontal = RekapSpacing.Section, vertical = RekapSpacing.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
        ) {
            RekapGlyph(RekapIcon.Refresh, Modifier.size(RekapSize.IconSmall), RekapColor.OnPop)
            Text(stringResource(R.string.retry), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun DraftCenteredState(
    icon: RekapIcon,
    title: String,
    body: String,
    containerColor: Color,
    contentColor: Color,
    spacing: Dp = RekapSpacing.Tight,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.PageVertical),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            Box(
                Modifier.size(RekapSize.IconEmpty).background(containerColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                RekapGlyph(icon, Modifier.size(RekapSize.IconHero), contentColor)
            }
            Column(
                Modifier.widthIn(max = RekapSize.EmptyTextMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = RekapTextSize.EmptyTitle,
                        lineHeight = RekapTextSize.EmptyTitleLine,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = RekapColor.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RekapColor.MutedText,
                    textAlign = TextAlign.Center,
                )
            }
            if (action != null) {
                action()
            }
        }
    }
}

@Composable
private fun DraftList(visible: List<Income>, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = RekapSpacing.Section),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
    ) {
        itemsIndexed(items = visible, key = { _, income -> income.id }) { index, income ->
            DraftRow(
                income = income,
                first = index == 0,
                last = index == visible.lastIndex,
                onClick = { onOpen(income.id) },
            )
        }
    }
}

@Composable
private fun DraftRow(income: Income, first: Boolean, last: Boolean, onClick: () -> Unit) {
    val confirmed = income.status == "converted"
    val incomplete = !confirmed && (income.amount <= 0 || income.paidOn.isBlank())
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { role = androidx.compose.ui.semantics.Role.Button },
        shape = draftRowShape(first, last),
        color = RekapColor.Panel,
        contentColor = RekapColor.Ink,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = RekapSize.DraftRowTall)
                .padding(horizontal = RekapSpacing.Page, vertical = RekapSpacing.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            Box(
                Modifier
                    .size(width = RekapSize.ThumbWidth, height = RekapSize.ThumbHeight)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RekapShape.Panel),
                contentAlignment = Alignment.Center,
            ) {
                RekapGlyph(RekapIcon.Document, Modifier.size(RekapSize.IconLarge), RekapColor.MutedText)
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
            ) {
                if (income.amount > 0) {
                    Text(remember(income.amount) { money(income.amount) }, style = MaterialTheme.typography.titleMedium)
                }
                Text(draftTitle(income), style = MaterialTheme.typography.titleSmall)
                Text(draftMeta(income), style = MaterialTheme.typography.bodySmall, color = RekapColor.MutedText)
                DraftStatusChip(confirmed = confirmed, incomplete = incomplete)
            }
            RekapGlyph(RekapIcon.ChevronRight, Modifier.size(RekapSize.IconSmall), RekapColor.MutedText)
        }
    }
}

@Composable
private fun draftTitle(income: Income): String = when {
    income.source == MandiriSource -> stringResource(R.string.draf_source_livin)
    income.source == "Manual" -> stringResource(R.string.draf_source_manual)
    income.source.isNotBlank() -> income.source
    else -> stringResource(R.string.draf_source_evidence)
}

@Composable
private fun draftMeta(income: Income): String {
    val parts = mutableListOf<String>()
    when {
        income.amount <= 0 && income.paidOn.isBlank() ->
            parts += stringResource(R.string.draf_amount_date_missing)
        income.amount <= 0 -> parts += stringResource(R.string.draf_amount_missing)
        income.payerName.isNotBlank() -> parts += income.payerName
    }
    if (income.paidOn.isNotBlank()) {
        parts += displayDate(income.paidOn)
    } else if (income.amount > 0) {
        parts += stringResource(R.string.draf_date_missing)
    }
    if (parts.isEmpty()) parts += stringResource(R.string.draf_date_missing)
    return parts.joinToString(" • ")
}

@Composable
private fun DraftStatusChip(confirmed: Boolean, incomplete: Boolean) {
    val background: Color
    val foreground: Color
    val icon: RekapIcon
    val text: String
    when {
        confirmed -> {
            background = RekapColor.SuccessSurface
            foreground = RekapColor.Success
            icon = RekapIcon.Check
            text = stringResource(R.string.design_income_confirmed)
        }
        incomplete -> {
            background = MaterialTheme.colorScheme.errorContainer
            foreground = MaterialTheme.colorScheme.onErrorContainer
            icon = RekapIcon.Alert
            text = stringResource(R.string.draf_status_review)
        }
        else -> {
            background = RekapColor.InfoSurface
            foreground = RekapColor.Pink
            icon = RekapIcon.Clock
            text = stringResource(R.string.draf_status_review)
        }
    }
    Row(
        Modifier
            .background(background, RekapShape.Square)
            .padding(horizontal = RekapSpacing.Small, vertical = RekapSpacing.Micro),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
    ) {
        RekapGlyph(icon, Modifier.size(RekapSize.IconMicro), foreground)
        Text(
            text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = RekapTextSize.CaptionCompact,
                lineHeight = RekapTextSize.CaptionCompactLine,
                fontWeight = FontWeight.SemiBold,
            ),
            color = foreground,
        )
    }
}

@Composable
private fun draftRowShape(first: Boolean, last: Boolean): RoundedCornerShape {
    val outer = dimensionResource(R.dimen.radius_card)
    val inner = dimensionResource(R.dimen.radius_square)
    return RoundedCornerShape(
        topStart = if (first) outer else inner,
        topEnd = if (first) outer else inner,
        bottomStart = if (last) outer else inner,
        bottomEnd = if (last) outer else inner,
    )
}

/**
 * Ikon Stitch digambar dengan Canvas karena Material Symbols belum menjadi
 * dependency proyek. Semua ikon dekoratif; teks di sekitarnya membawa makna.
 */
