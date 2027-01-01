package id.ac.rekaptf.view.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.rekaptf.R
import id.ac.rekaptf.modeldata.Directory
import id.ac.rekaptf.modeldata.Income
import id.ac.rekaptf.modeldata.Period
import id.ac.rekaptf.modeldata.Recap
import id.ac.rekaptf.modeldata.Wallet
import id.ac.rekaptf.modeldata.displayDate
import id.ac.rekaptf.modeldata.money
import id.ac.rekaptf.repository.RekapRepository
import id.ac.rekaptf.ui.theme.RekapColor
import id.ac.rekaptf.ui.theme.RekapShape
import id.ac.rekaptf.ui.theme.RekapSize
import id.ac.rekaptf.ui.theme.RekapSpacing
import id.ac.rekaptf.view.components.ActionRow
import id.ac.rekaptf.view.components.CompositionTile
import id.ac.rekaptf.view.components.EmptyState
import id.ac.rekaptf.view.components.ErrorText
import id.ac.rekaptf.view.components.FormPage
import id.ac.rekaptf.view.components.HeroSummary
import id.ac.rekaptf.view.components.InfoPanel
import id.ac.rekaptf.view.components.PageTitle
import id.ac.rekaptf.view.components.Progress
import id.ac.rekaptf.view.components.RekapGlyph
import id.ac.rekaptf.view.components.RekapIcon
import id.ac.rekaptf.view.components.ScreenBar
import id.ac.rekaptf.view.components.SectionHeader
import id.ac.rekaptf.view.income.IncomeCard
import id.ac.rekaptf.viewmodel.AccountState
import id.ac.rekaptf.viewmodel.WorkState
import kotlin.math.roundToInt

internal data class HomeCategoryTotal(val label: String, val amount: Long, val share: Int)

internal data class HomeData(
    val recap: Recap,
    val categories: List<HomeCategoryTotal>,
    val recent: List<Income>,
    val draftsToReview: Int,
    val wallets: List<Wallet>? = null,
)

/**
 * Data untuk Beranda: rekap bulan aktif, komposisi kategori, dan draf
 * yang belum dikonfirmasi. Hanya transaksi terkonfirmasi yang dihitung.
 */
internal suspend fun loadHome(
    repository: RekapRepository,
    uncategorized: String,
    range: id.ac.rekaptf.modeldata.DateRange = Period.MONTH.range(),
): HomeData = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
    val recap = repository.recap(range)
    val names = repository.list(Directory.Categories).associate { it.id to it.name }
    val pending = repository.listIncome(drafts = true).count { it.status != "converted" }
    val categories = recap.items
        .groupingBy { income -> names[income.categoryId] ?: uncategorized }
        .fold(0L) { sum, item -> sum + item.amount }
        .map { (label, amount) ->
            HomeCategoryTotal(
                label = label,
                amount = amount,
                share = if (recap.total > 0) (amount * 100.0 / recap.total).roundToInt() else 0,
            )
        }
        .sortedByDescending { it.amount }
        .take(2)
    HomeData(
        recap = recap,
        categories = categories,
        recent = recap.items.sortedByDescending { it.paidOn }.take(3),
        draftsToReview = pending,
        wallets = try {
            repository.wallets().filterNot { it.archived }
        } catch (_: java.io.IOException) {
            null
        },
    )
}

@Composable
internal fun HomeScreen(
    onWallets: () -> Unit,
    business: String,
    summary: WorkState,
    onRetrySummary: () -> Unit,
    onDrafts: () -> Unit,
    onRecap: () -> Unit,
    onTransactions: () -> Unit,
    onOpenIncome: (String) -> Unit,
    onManage: () -> Unit,
) {
    FormPage {
        HomeHeader(business, onManage)
        MonthlySummary(summary, onRetrySummary, onRecap)
        WalletSummary(summary.value as? HomeData, onWallets)
        CategoryComposition(summary)
        DraftsPanel(summary, onDrafts)
        RecentTransactions(summary, onTransactions, onOpenIncome)
    }
}

/** Header Beranda: identitas usaha di kiri, akses Data dan akun tetap satu tujuan. */
@Composable
private fun HomeHeader(business: String, onManage: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary,
        ) {
            RekapGlyph(RekapIcon.Receipt, Modifier.padding(9.dp), MaterialTheme.colorScheme.onPrimary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RekapSpacing.TextGap)) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                business,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val accountLabel = stringResource(R.string.shell_data_account)
        FilledIconButton(
            onClick = onManage,
            modifier = Modifier.size(48.dp).semantics { contentDescription = accountLabel },
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        ) {
            RekapGlyph(RekapIcon.Account, Modifier.size(22.dp), MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun MonthlySummary(summary: WorkState, onRetry: () -> Unit, onRecap: () -> Unit) {
    when (val data = summary.value as? HomeData) {
        null -> if (summary.error != null) {
            SurfaceError(onRetry)
        } else {
            Progress()
        }
        else -> {
            val range = data.recap.range
            HeroSummary(
                caption = stringResource(R.string.shell_month_total),
                meta = if (range.from == range.to) {
                    displayDate(range.from)
                } else {
                    stringResource(R.string.home_range, displayDate(range.from), displayDate(range.to))
                },
                amount = remember(data.recap.total) { money(data.recap.total) },
                supporting = stringResource(R.string.home_confirmed_count, data.recap.count),
                footnote = stringResource(R.string.home_drafts_excluded),
                actionLabel = stringResource(R.string.home_recap),
                onAction = onRecap,
                amountColor = MaterialTheme.colorScheme.inverseOnSurface,
                shape = RekapShape.Hero,
            )
        }
    }
}

@Composable
private fun SurfaceError(onRetry: () -> Unit) {
    InfoPanel(
        title = stringResource(R.string.shell_summary_error),
        body = null,
        trailing = stringResource(R.string.retry),
        onClick = onRetry,
    )
}

@Composable
private fun CategoryComposition(summary: WorkState) {
    val data = summary.value as? HomeData ?: return
    if (data.categories.isEmpty()) return
    SectionHeader(title = stringResource(R.string.home_composition))
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        data.categories.forEachIndexed { index, category ->
            CompositionTile(
                label = category.label,
                color = if (index == 0) RekapColor.Sky else RekapColor.Success,
                amount = remember(category.amount) { money(category.amount) },
                sharePercent = category.share,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Ringkasan draf: jumlah yang belum masuk rekap dan tautan ke tab Draf. */
@Composable
private fun DraftsPanel(summary: WorkState, onDrafts: () -> Unit) {
    val data = summary.value as? HomeData ?: return
    val pending = data.draftsToReview
    if (pending == 0) return
    Surface(
        onClick = onDrafts,
        modifier = Modifier.fillMaxWidth(),
        shape = RekapShape.TransactionCard,
        color = RekapColor.Pink,
        contentColor = RekapColor.OnPop,
    ) {
        Row(
            Modifier.padding(RekapSpacing.Card),
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.home_drafts), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.home_drafts_pending, pending), style = MaterialTheme.typography.bodySmall)
            }
            Surface(color = RekapColor.OnPop, contentColor = RekapColor.Ink, shape = RekapShape.Badge) {
                Text(stringResource(R.string.home_open_drafts), Modifier.padding(RekapSpacing.Tight),
                    style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Daftar transaksi terbaru akun aktif; detail tetap memakai tujuan yang sudah ada. */
@Composable
private fun RecentTransactions(
    summary: WorkState,
    onTransactions: () -> Unit,
    onOpenIncome: (String) -> Unit,
) {
    val data = summary.value as? HomeData ?: return
    SectionHeader(
        title = stringResource(R.string.home_latest),
        actionLabel = stringResource(R.string.home_all),
        onAction = onTransactions,
    )
    if (data.recent.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.home_latest_empty),
            body = stringResource(R.string.home_latest_empty_body),
        )
    } else {
        Column {
            data.recent.forEach { income ->
                IncomeCard(income) { onOpenIncome(income.id) }
            }
        }
    }
}

@Composable
internal fun DataAccountScreen(
    state: AccountState,
    business: String,
    onBack: () -> Unit,
    onWallets: () -> Unit,
    onCategories: () -> Unit,
    onPayers: () -> Unit,
    onSavedRecaps: () -> Unit,
    onSnapshot: () -> Unit,
    onSignOut: () -> Unit,
) {
    FormPage {
        ScreenBar(onBack = onBack, enabled = !state.busy) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PageTitle(stringResource(R.string.shell_data_account))
        Column {
            SectionHeader(stringResource(R.string.account_group_business))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RekapShape.BentoLarge,
                color = RekapColor.Accent,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ) {
                Column(
                    Modifier.padding(RekapSpacing.Card),
                    verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
                ) {
                    Text(
                        stringResource(R.string.account_role_line),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                    )
                    Text(business, style = MaterialTheme.typography.headlineSmall, color = RekapColor.OnPop)
                }
            }
            ActionRow(stringResource(R.string.wallet_title), enabled = !state.busy, onClick = onWallets)
            Row(
                Modifier.padding(top = RekapSpacing.Small).height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
            ) {
                ActionRow(
                    label = stringResource(R.string.work_category),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    accent = RekapColor.Success,
                    enabled = !state.busy,
                    onClick = onCategories,
                )
                ActionRow(
                    label = stringResource(R.string.account_payers),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    accent = RekapColor.Pink,
                    enabled = !state.busy,
                    onClick = onPayers,
                )
            }
        }
        Column {
            SectionHeader(stringResource(R.string.account_group_recap))
            ActionRow(
                label = stringResource(R.string.work_saved_recaps),
                detail = stringResource(R.string.design_saved_recap_note),
                enabled = !state.busy,
                onClick = onSavedRecaps,
            )
            ActionRow(
                label = stringResource(R.string.work_open_snapshot),
                detail = stringResource(R.string.design_snapshot_read_only),
                enabled = !state.busy,
                onClick = onSnapshot,
            )
        }
        if (state.busy) Progress()
        state.error?.let { ErrorText(it) }
        Button(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().heightIn(min = RekapSize.Action),
            enabled = !state.busy,
            colors = ButtonDefaults.buttonColors(containerColor = RekapColor.DangerSurface, contentColor = RekapColor.Danger),
        ) {
            Text(stringResource(R.string.sign_out))
        }
    }
}

@Composable
private fun WalletSummary(data: HomeData?, manage: () -> Unit) {
    SectionHeader(stringResource(R.string.wallet_title), stringResource(R.string.home_manage_wallets), manage)
    if (data == null) return
    val wallets = data.wallets
    if (wallets == null) {
        Text(stringResource(R.string.shell_summary_error))
        return
    }
    val totals = remember(data) {
        data.recap.items.groupingBy { it.walletId }.fold(0L) { sum, item -> sum + item.amount }
    }
    wallets.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            pair.forEach { wallet ->
                Surface(
                    onClick = manage,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (wallet.isDefault) MaterialTheme.colorScheme.surfaceContainerHigh
                        else MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(wallet.name, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall)
                            if (wallet.isDefault) {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                                    Text(stringResource(R.string.home_primary_badge), Modifier.padding(7.dp, 4.dp),
                                        style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Text(money(totals[wallet.id] ?: 0L), style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.shell_month_total), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
