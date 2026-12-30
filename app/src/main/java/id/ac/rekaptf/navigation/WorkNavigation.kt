package id.ac.rekaptf.navigation

import android.net.Uri
import id.ac.rekaptf.ui.wallet.WalletRoute
import id.ac.rekaptf.ui.wallet.WalletEditorRoute
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import id.ac.rekaptf.ui.account.AccountViewModel
import id.ac.rekaptf.ui.evidence.EvidenceRoute
import id.ac.rekaptf.ui.income.IncomeEditorRoute
import id.ac.rekaptf.ui.income.IncomeListRoute
import id.ac.rekaptf.ui.income.LocalWorkAccountHeader
import id.ac.rekaptf.ui.income.WorkAccountHeader
import id.ac.rekaptf.ui.recap.RecapRoute
import id.ac.rekaptf.ui.recap.SavedRecapEditorRoute
import id.ac.rekaptf.ui.recap.SavedRecapListRoute
import id.ac.rekaptf.ui.recap.SnapshotRoute

internal const val WalletsPath = "wallets"
internal const val EvidencePath = "evidence"
internal const val DraftsPath = "drafts"
internal const val TransactionsPath = "transactions"
internal const val RecapPath = "recap"

internal const val SavedPath = "saved-recaps"
internal const val SnapshotPath = "snapshot"
private const val IdArg = "id"
private const val PickAgain = "pick-again"
private const val NewRecap = "new"
private const val NewManualIncome = "manual"
private const val SavedRecapResult = "$RecapPath/$SavedPath/{$IdArg}"

internal fun NavGraphBuilder.workRoutes(
    nav: NavHostController,
    account: AccountViewModel,
    home: String,
    onManageAccount: () -> Unit,
) {
    val repository = account.repository
    val expired = account::sessionExpired
    val back: () -> Unit = { nav.popBackStack() }
    val openIncome: (String) -> Unit = { id ->
        // Ketukan ganda tidak boleh menumpuk dua tujuan detail yang sama.
        // currentDestination.route menyimpan pola "transactions/{id}", bukan ID konkret;
        // bandingkan pola + nilai argumen entri aktif.
        if (!nav.isShowing("$TransactionsPath/{$IdArg}", id)) {
            nav.navigate(itemPath(TransactionsPath, id)) { launchSingleTop = true }
        }
    }
    val openSaved: () -> Unit = {
        if (nav.currentDestination?.route != SavedRecapResult || !nav.popBackStack(SavedPath, inclusive = false)) {
            nav.navigate(SavedPath) { launchSingleTop = true }
        }
    }
    val openFile: () -> Unit = { nav.navigate(SnapshotPath) { launchSingleTop = true } }

    val showDrafts: () -> Unit = {
        if (!nav.popBackStack(DraftsPath, inclusive = false)) {
            nav.navigate(DraftsPath) {
                popUpTo(EvidencePath) { inclusive = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    composable(EvidencePath) { entry ->
        EvidenceRoute(
            repository = repository,
            onExpired = expired,
            onBack = back,
            onDraft = { id ->
                if (nav.currentBackStackEntry == entry) {
                    showDrafts()
                    nav.navigate(itemPath(DraftsPath, id)) { launchSingleTop = true }
                }
            },
            onManual = { if (nav.currentBackStackEntry == entry) nav.openManualIncome() },
            consumeReselect = { entry.savedStateHandle.remove<Boolean>(PickAgain) == true },
            onBatchDrafts = { if (nav.currentBackStackEntry == entry) showDrafts() },
            onOpenDraft = { id ->
                // Buka draf di atas hasil per gambar; kembali tetap ke hasil batch.
                // Hanya entri asal yang masih aktif boleh memicu; pola rute + argumen ID dibandingkan.
                if (nav.currentBackStackEntry == entry && !nav.isShowing("$DraftsPath/{$IdArg}", id)) {
                    nav.navigate(itemPath(DraftsPath, id)) { launchSingleTop = true }
                }
            },
        )
    }
    for (path in listOf(DraftsPath, TransactionsPath)) {
        val drafts = path == DraftsPath
        composable(path) { entry ->
            val open: (String) -> Unit = { id ->
                // Entri asal masih aktif + pola "path/{id}" + ID konkret; ketukan ganda diabaikan.
                if (nav.currentBackStackEntry == entry && !nav.isShowing("$path/{$IdArg}", id)) {
                    nav.navigate(itemPath(path, id)) { launchSingleTop = true }
                }
            }
            // Header bersama untuk Draf dan Transaksi; dipasok dari akun aktif.
            val header by account.state.collectAsStateWithLifecycle()
            CompositionLocalProvider(
                LocalWorkAccountHeader provides WorkAccountHeader(
                    business = header.businessName.orEmpty(),
                    onManage = onManageAccount,
                ),
            ) {
            if (drafts) {
                val accountState by account.state.collectAsStateWithLifecycle()
                IncomeListRoute(
                    repository, drafts, expired, back,
                    onOpen = open,
                    businessName = accountState.businessName.orEmpty(),
                    onManage = onManageAccount,
                )
            } else {
                IncomeListRoute(repository, drafts, expired, back, onOpen = open)
            }
            }
        }
        composable("$path/{$IdArg}") { entry ->
            val id = entry.arguments?.getString(IdArg) ?: return@composable
            val isManual = !drafts && id == NewManualIncome
            IncomeEditorRoute(
                repository = repository,
                drafts = drafts,
                id = id,
                onExpired = expired,
                onBack = back,
                creatingManual = isManual,
                onManual = { if (nav.currentBackStackEntry == entry) nav.openManualIncome() },
                onReselect = {
                    if (nav.currentBackStackEntry == entry) {
                        nav.navigate(EvidencePath) { launchSingleTop = true }
                        nav.currentBackStackEntry?.savedStateHandle?.set(PickAgain, true)
                    }
                },
                onDeleted = {
                    if (nav.currentBackStackEntry == entry) {
                        nav.popBackStack()
                    }
                },
            ) { transactionId ->
                if (nav.currentBackStackEntry == entry) {
                    if (isManual) {
                        if (nav.popBackStack()) openIncome(transactionId)
                        return@IncomeEditorRoute
                    }
                    // Drop the confirmed editor before saving the drafts tab state.
                    nav.popBackStack(DraftsPath, inclusive = false)
                    nav.navigate(TransactionsPath) {
                        popUpTo(home) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                    openIncome(transactionId)
                }
            }
        }
    }
    composable(WalletsPath) { entry ->
        WalletRoute(repository, expired, back,
            onEdit = { id -> if (nav.currentBackStackEntry == entry) nav.navigate(itemPath(WalletsPath, id)) },
            onHistory = { id -> if (nav.currentBackStackEntry == entry) nav.navigate(itemPath(WalletsPath, id) + "/history") },
        )
    }
    composable("$WalletsPath/{$IdArg}") { entry ->
        val wallet = entry.arguments?.getString(IdArg) ?: return@composable
        WalletEditorRoute(repository, wallet.takeUnless { it == "new" }, expired, back)
    }
    composable("$WalletsPath/{$IdArg}/history") { entry ->
        val wallet = entry.arguments?.getString(IdArg) ?: return@composable
        IncomeListRoute(repository, false, expired, back, openIncome, initialWallet = wallet)
    }
    composable(RecapPath) {
        RecapRoute(repository, expired, back, openSaved, openFile, openIncome)
    }
    composable(SavedRecapResult) { entry ->
        val id = entry.arguments?.getString(IdArg) ?: return@composable
        RecapRoute(repository, expired, back, openSaved, openFile, openIncome, savedId = id)
    }
    composable(SavedPath) {
        SavedRecapListRoute(
            repository, expired, back,
            onEdit = { id -> nav.navigate(itemPath(SavedPath, id ?: NewRecap)) { launchSingleTop = true } },
            onOpen = { savedId -> nav.navigate(itemPath("$RecapPath/$SavedPath", savedId)) { launchSingleTop = true } },
        )
    }
    composable("$SavedPath/{$IdArg}") { entry ->
        val id = entry.arguments?.getString(IdArg) ?: return@composable
        SavedRecapEditorRoute(repository, id.takeUnless { it == NewRecap }, expired, back) { savedId ->
            if (nav.currentBackStackEntry == entry) {
                nav.navigate(itemPath("$RecapPath/$SavedPath", savedId)) {
                    popUpTo(SavedPath)
                    launchSingleTop = true
                }
            }
        }
    }
    composable(SnapshotPath) {
        SnapshotRoute(back)
    }
}

private fun itemPath(collection: String, id: String): String = "$collection/${Uri.encode(id)}"

/**
 * Apakah tujuan [id] sudah terbuka? `currentDestination.route` menyimpan POLA rute
 * seperti `drafts/{id}` / `transactions/{id}`, bukan ID konkret. Bandingkan pola
 * rute + nilai argumen [IdArg] dari entri aktif.
 */
private fun NavHostController.isShowing(routePattern: String, id: String): Boolean =
    currentDestination?.route == routePattern &&
        currentBackStackEntry?.arguments?.getString(IdArg) == id

/** Rute detail transaksi, dipakai Beranda dan Rekap. */
internal fun incomePath(id: String): String = itemPath(TransactionsPath, id)

/** Membuka form catat manual; ketukan ganda diabaikan. */
internal fun NavHostController.openManualIncome() {
    if (!isShowing("$TransactionsPath/{$IdArg}", NewManualIncome)) {
        navigate(itemPath(TransactionsPath, NewManualIncome)) { launchSingleTop = true }
    }
}
