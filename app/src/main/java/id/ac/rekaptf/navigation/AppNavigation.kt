package id.ac.rekaptf.navigation

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.LayoutDirection
import id.ac.rekaptf.ui.components.theme.RekapMotion
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalWindowInfo
import id.ac.rekaptf.ui.components.RekapGlyph
import id.ac.rekaptf.ui.components.RekapIcon
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.ac.rekaptf.R
import id.ac.rekaptf.data.Directory
import id.ac.rekaptf.data.Period
import id.ac.rekaptf.ui.account.AccountScreen
import id.ac.rekaptf.ui.account.AccountViewModel
import id.ac.rekaptf.ui.components.theme.RekapColor
import id.ac.rekaptf.ui.components.theme.RekapShape
import id.ac.rekaptf.ui.components.theme.RekapSize
import id.ac.rekaptf.ui.components.theme.RekapSpacing
import id.ac.rekaptf.ui.components.tabContentOnResume
import id.ac.rekaptf.ui.components.workModel
import id.ac.rekaptf.ui.directory.DirectoryEditorRoute
import id.ac.rekaptf.ui.directory.DirectoryEditorViewModel
import id.ac.rekaptf.ui.directory.DirectoryListRoute
import id.ac.rekaptf.ui.directory.DirectoryListViewModel
import id.ac.rekaptf.ui.home.DataAccountScreen
import id.ac.rekaptf.ui.home.HomeScreen
import id.ac.rekaptf.ui.home.loadHome
import kotlinx.coroutines.launch

private const val SignIn = "sign-in"
private const val Home = "home"
private const val DataAccount = "data-account"
private const val RecordId = "recordId"
private const val NewRecord = "new"

private enum class RootTab(val path: String, @StringRes val label: Int) {
    HomeTab(Home, R.string.home),
    EvidenceTab(DraftsPath, R.string.shell_tab_evidence),
    TransactionsTab(TransactionsPath, R.string.shell_tab_transactions),
    RecapTab(RecapPath, R.string.shell_tab_recap),
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    RootTab.entries.any { it.path == initialState.destination.route } &&
        RootTab.entries.any { it.path == targetState.destination.route }

@Composable
internal fun RekapApp(account: AccountViewModel = viewModel()) {
    val state by account.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val business = state.businessName
    if (business == null) {
        Scaffold(
            modifier = Modifier.imePadding(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            AccountNavigation(Modifier.padding(padding).consumeWindowInsets(padding), account)
        }
    } else {
        CompositionLocalProvider(LocalViewModelStoreOwner provides account.sessionScreens) {
            HomeNavigation(business, account, snackbar)
        }
    }
}

@Composable
private fun AccountNavigation(modifier: Modifier, account: AccountViewModel) {
    val nav = rememberNavController()
    RekapNavHost(nav, startDestination = SignIn, modifier = modifier) {
        composable(SignIn) {
            val screenState by account.state.collectAsStateWithLifecycle()
            AccountScreen(
                state = screenState,
                onEdit = account::clearError,
                onGoogle = { identity -> account.continueWithGoogle(identity) },
                onGoogleLink = account::linkGoogle,
                onGoogleCancel = account::cancelGoogleLink,
                onGoogleFailure = account::reportGoogleFailure,
            )
        }
    }
}

@Composable
private fun HomeNavigation(
    business: String,
    account: AccountViewModel,
    snackbar: SnackbarHostState,
) {
    val nav = rememberNavController()
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var addMenuOpen by remember { mutableStateOf(false) }
    val openEvidence: () -> Unit = {
        // Cegah ketukan ganda membuka dua layar Tambah Bukti.
        if (nav.currentDestination?.route != EvidencePath) {
            nav.navigate(EvidencePath) { launchSingleTop = true }
        }
    }
    val openAccount: () -> Unit = {
        // Satu callback untuk header Beranda dan Draf; rute tetap milik AppNavigation.
        if (nav.currentDestination?.route != DataAccount) {
            nav.navigate(DataAccount) { launchSingleTop = true }
        }
    }
    LaunchedEffect(keyboardOpen) {
        if (keyboardOpen) addMenuOpen = false
    }
    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // Observe the destination here so a tab change only invalidates the bottom bar.
            val entry by nav.currentBackStackEntryAsState()
            val active = RootTab.entries.firstOrNull { it.path == entry?.destination?.route }
            if (active != null && !keyboardOpen) {
                RootTabs(active, nav::openRoot, onAdd = { addMenuOpen = true })
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        RekapNavHost(
            nav,
            startDestination = Home,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            composable(Home) {
                val summaryModel = workModel(account::sessionExpired)
                val uncategorized = stringResource(R.string.home_uncategorized)
                val load = {
                    val range = Period.MONTH.range()
                    val key = Triple(range, account.repository.ledgerRevision.value, uncategorized)
                    summaryModel.loadTab(R.string.shell_summary_error, key) {
                        loadHome(account.repository, uncategorized, range)
                    }
                }
                val summary = summaryModel.tabContentOnResume(load)
                HomeScreen(
                    onWallets = { nav.navigate(WalletsPath) { launchSingleTop = true } },
                    business = business,
                    summary = summary,
                    onRetrySummary = load,
                    onDrafts = { nav.openRoot(RootTab.EvidenceTab) },
                    onRecap = { nav.openRoot(RootTab.RecapTab) },
                    onTransactions = { nav.openRoot(RootTab.TransactionsTab) },
                    onOpenIncome = { id ->
                        // Hanya pemicu saat layar Beranda masih aktif; ketukan ganda diabaikan.
                        if (nav.currentDestination?.route != incomePath(id)) {
                            nav.navigate(incomePath(id)) { launchSingleTop = true }
                        }
                    },
                    onManage = openAccount,
                )
            }
            composable(DataAccount) {
                val state by account.state.collectAsStateWithLifecycle()
                DataAccountScreen(
                    state = state,
                    business = business,
                    onBack = { nav.popBackStack() },
                    onWallets = { nav.navigate(WalletsPath) { launchSingleTop = true } },
                    onCategories = { nav.navigate(Directory.Categories.path) { launchSingleTop = true } },
                    onPayers = { nav.navigate(Directory.Payers.path) { launchSingleTop = true } },
                    onSavedRecaps = { nav.navigate(SavedPath) { launchSingleTop = true } },
                    onSnapshot = { nav.navigate(SnapshotPath) { launchSingleTop = true } },
                    onSignOut = account::signOut,
                )
            }
            Directory.entries.forEach { directory ->
                directoryRoutes(nav, directory, account) { message ->
                    scope.launch { snackbar.showSnackbar(context.getString(message)) }
                }
            }
            workRoutes(nav, account, home = Home, onManageAccount = openAccount)
        }
    }
    if (addMenuOpen) {
        AddIncomeSheet(
            onDismiss = { addMenuOpen = false },
            onEvidence = {
                addMenuOpen = false
                openEvidence()
            },
            onManual = {
                addMenuOpen = false
                nav.openManualIncome()
            },
        )
    }
}

@Composable
private fun RekapNavHost(
    nav: NavHostController,
    startDestination: String,
    modifier: Modifier,
    builder: NavGraphBuilder.() -> Unit,
) {
    val context = LocalContext.current
    val lightMotion = remember(context) {
        context.getSystemService(android.app.ActivityManager::class.java).let {
            it.isLowRamDevice || it.memoryClass <= 192
        }
    }
    val direction = if (androidx.compose.ui.platform.LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    val distance = with(LocalDensity.current) { RekapMotion.slideDistance.roundToPx() } * direction
    fun AnimatedContentTransitionScope<NavBackStackEntry>.enter(back: Boolean): androidx.compose.animation.EnterTransition {
        val fade = fadeIn(RekapMotion.fadeIn)
        if (lightMotion) return fade
        val sign = if (isTabSwitch()) {
            val from = RootTab.entries.indexOfFirst { it.path == initialState.destination.route }
            val to = RootTab.entries.indexOfFirst { it.path == targetState.destination.route }
            to.compareTo(from)
        } else if (back) -1 else 1
        return fade + slideInHorizontally(RekapMotion.slide) { sign * distance }
    }
    NavHost(
        navController = nav,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { enter(back = false) },
        exitTransition = { fadeOut(RekapMotion.fadeOut) },
        popEnterTransition = { enter(back = true) },
        popExitTransition = { fadeOut(RekapMotion.fadeOut) },
        builder = builder,
    )
}

private fun NavHostController.openRoot(tab: RootTab) {
    if (currentDestination?.route == tab.path) return
    navigate(tab.path) {
        popUpTo(Home) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun RootTabs(
    active: RootTab,
    onSelect: (RootTab) -> Unit,
    onAdd: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    NavigationBar(
        modifier = Modifier.padding(horizontal = RekapSpacing.Small),
        containerColor = colors.background,
        contentColor = colors.onSurface,
        tonalElevation = 0.dp,
        windowInsets = NavigationBarDefaults.windowInsets,
    ) {
        val slot = Offset((active.ordinal / 2).toFloat(), (active.ordinal % 2).toFloat())
        val head = animateOffsetAsState(slot, RekapMotion.indicator, label = "tabHead")
        val tail = animateOffsetAsState(slot, RekapMotion.tail, label = "tabTail")
        val pill = RekapColor.Ink
        val touch = RekapSize.Touch
        val margin = RekapSpacing.Small
        // Tie the reveal to the moving pill, including when it reverses before settling.
        val arrival = remember(slot) {
            { (1f - (head.value - slot).getDistanceSquared()).coerceIn(0f, 1f) }
        }
        Row(
            Modifier.fillMaxWidth().graphicsLayer().drawBehind {
                val button = touch.roundToPx().toFloat()
                val centerWidth = button + 2 * margin.roundToPx()
                val pair = (size.width - centerWidth) / 2
                val width = (pair - button).coerceAtLeast(0f)
                fun left(slot: Offset): Float {
                    val x = slot.x * (pair + centerWidth) + slot.y * button
                    return if (layoutDirection == LayoutDirection.Rtl) size.width - width - x else x
                }
                val x = left(head.value)
                val lag = (left(tail.value) - x).coerceIn(-width / 3, width / 3)
                val start = (x + minOf(0f, lag)).coerceAtLeast(0f)
                val end = (x + width + maxOf(0f, lag)).coerceAtMost(size.width)
                drawRoundRect(
                    color = pill,
                    topLeft = Offset(start, 0f),
                    size = Size(end - start, size.height),
                    cornerRadius = CornerRadius(size.height / 2),
                )
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TabPair(RootTab.HomeTab, RootTab.EvidenceTab, active, onSelect, arrival)
            AddIncomeButton(onClick = onAdd)
            TabPair(RootTab.TransactionsTab, RootTab.RecapTab, active, onSelect, arrival)
        }
    }
}

@Composable
private fun RowScope.TabPair(
    first: RootTab,
    second: RootTab,
    active: RootTab,
    onSelect: (RootTab) -> Unit,
    arrival: () -> Float,
) {
    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        val density = LocalDensity.current
        val width = LocalWindowInfo.current.containerSize.width
        val compact = density.fontScale > 1.15f || width < with(density) { (RekapSize.Touch * 8).roundToPx() }
        val containsActive = active == first || active == second
        for (tab in listOf(first, second)) {
            val selected = tab == active
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale = animateFloatAsState(
                if (pressed) RekapMotion.PressScale else 1f,
                if (pressed) RekapMotion.press else RekapMotion.release,
                label = "tabPress",
            )
            val label = stringResource(tab.label)
            val slot = if (containsActive && !selected) Modifier.width(RekapSize.Touch) else Modifier.weight(1f)
            Box(
                slot.heightIn(min = RekapSize.Touch)
                    .clip(RekapShape.Badge)
                    .selectable(
                        selected = selected,
                        interactionSource = interaction,
                        indication = androidx.compose.material3.ripple(),
                        role = Role.Tab,
                        onClick = { onSelect(tab) },
                    )
                    .semantics { if (!selected) contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                val tint = if (selected) RekapColor.OnPop else RekapColor.MutedText
                CompositionLocalProvider(LocalContentColor provides tint) {
                    Row(
                        modifier = Modifier.graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            alpha = if (selected) arrival() else 1f
                        },
                        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!selected || !compact) TabGlyph(tab)
                        if (selected) Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddIncomeButton(onClick: () -> Unit) {
    val label = stringResource(R.string.shell_add_income)
    Box(
        modifier = Modifier.padding(horizontal = RekapSpacing.Small),
        contentAlignment = Alignment.Center,
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier
                .size(RekapSize.Touch)
                .semantics { contentDescription = label },
            shapes = IconButtonDefaults.shapes(),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = RekapColor.Accent,
                contentColor = RekapColor.OnPop,
            ),
        ) {
            PlusGlyph(Modifier.size(RekapSize.IconSmall))
        }
    }
}

@Composable
private fun PlusGlyph(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    val stroke = with(LocalDensity.current) { RekapSize.StrokeGlyphRegular.toPx() }
    Canvas(modifier) {
        val inset = size.minDimension * 0.22f
        drawLine(
            tint,
            Offset(size.width / 2, inset),
            Offset(size.width / 2, size.height - inset),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            tint,
            Offset(inset, size.height / 2),
            Offset(size.width - inset, size.height / 2),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddIncomeSheet(
    onDismiss: () -> Unit,
    onEvidence: () -> Unit,
    onManual: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RekapShape.SheetTop,
        containerColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.70f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RekapSpacing.Page)
                .padding(bottom = RekapSize.Touch + RekapSpacing.Section)
                .clip(RekapShape.BentoLarge)
                .background(RekapColor.Surface)
                .verticalScroll(rememberScrollState())
                .padding(RekapSpacing.Card),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
        ) {
            Text(
                stringResource(R.string.shell_add_income),
                style = MaterialTheme.typography.titleLarge,
                color = RekapColor.Ink,
            )
            Column(
                modifier = Modifier.clip(RekapShape.TransactionCard),
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.TextGap),
            ) {
                AddIncomeOption(
                    title = stringResource(R.string.shell_add_income_evidence),
                    highlighted = true,
                    body = stringResource(R.string.shell_add_income_evidence_body),
                    onClick = onEvidence,
                )
                AddIncomeOption(
                    title = stringResource(R.string.shell_add_income_manual),
                    body = stringResource(R.string.shell_add_income_manual_body),
                    onClick = onManual,
                )
            }
        }
    }
}

@Composable
private fun AddIncomeOption(
    title: String,
    body: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RekapShape.Square,
        color = if (highlighted) RekapColor.Accent else RekapColor.InfoSurface,
        contentColor = if (highlighted) RekapColor.OnPop else RekapColor.Ink,
    ) {
        Row(
            modifier = Modifier.padding(RekapSpacing.Card),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    body,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (highlighted) RekapColor.PopMuted else RekapColor.MutedText,
                )
            }
            RekapGlyph(RekapIcon.ChevronRight,
                modifier = Modifier.size(RekapSize.IconCompact),
                tint = LocalContentColor.current,
            )
        }
    }
}

@Composable
private fun TabGlyph(tab: RootTab) {
    val tint = LocalContentColor.current
    Canvas(Modifier.size(22.dp)) {
        val scale = size.width / 24f
        fun line(x1: Int, y1: Int, x2: Int, y2: Int) {
            drawLine(
                tint, Offset(x1 * scale, y1 * scale), Offset(x2 * scale, y2 * scale),
                strokeWidth = 1.7.dp.toPx(), cap = StrokeCap.Round,
            )
        }
        when (tab) {
            RootTab.HomeTab -> {
                line(3, 11, 12, 4)
                line(12, 4, 21, 11)
                line(6, 10, 6, 20)
                line(6, 20, 18, 20)
                line(18, 20, 18, 10)
                line(12, 15, 12, 20)
            }
            RootTab.EvidenceTab -> {
                line(6, 4, 18, 4)
                line(18, 4, 18, 20)
                line(18, 20, 6, 20)
                line(6, 20, 6, 4)
                line(9, 9, 15, 9)
                line(9, 13, 15, 13)
            }
            RootTab.TransactionsTab -> {
                line(4, 8, 20, 8)
                line(16, 4, 20, 8)
                line(16, 12, 20, 8)
                line(20, 16, 4, 16)
                line(8, 12, 4, 16)
                line(8, 20, 4, 16)
            }
            RootTab.RecapTab -> {
                line(4, 20, 20, 20)
                line(7, 17, 7, 12)
                line(12, 17, 12, 7)
                line(17, 17, 17, 4)
            }
        }
    }
}

private fun NavGraphBuilder.directoryRoutes(
    nav: NavHostController,
    directory: Directory,
    account: AccountViewModel,
    notify: (Int) -> Unit,
) {
    val listPath = directory.path
    composable(listPath) {
        val model: DirectoryListViewModel = viewModel(factory = viewModelFactory {
            initializer { DirectoryListViewModel(account.repository, directory, account::sessionExpired) }
        })
        DirectoryListRoute(
            directory = directory,
            model = model,
            onBack = { nav.popBackStack() },
            onAdd = { nav.navigate("$listPath/$NewRecord") { launchSingleTop = true } },
            onOpen = { entry -> nav.navigate("$listPath/${Uri.encode(entry.id)}") { launchSingleTop = true } },
        )
    }
    composable("$listPath/{$RecordId}") { backStackEntry ->
        val id = backStackEntry.arguments?.getString(RecordId)?.takeUnless { it == NewRecord }
        val model: DirectoryEditorViewModel = viewModel(factory = viewModelFactory {
            initializer { DirectoryEditorViewModel(account.repository, directory, id, account::sessionExpired) }
        })
        DirectoryEditorRoute(
            directory = directory,
            creating = id == null,
            model = model,
            onBack = { nav.popBackStack() },
            onComplete = { message ->
                if (nav.currentBackStackEntry == backStackEntry && nav.popBackStack()) notify(message)
            },
        )
    }
}
