package id.ac.rekaptf.view.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import id.ac.rekaptf.R
import id.ac.rekaptf.service.GoogleIdentity
import id.ac.rekaptf.ui.theme.RekapColor
import id.ac.rekaptf.ui.theme.RekapShape
import id.ac.rekaptf.ui.theme.RekapSize
import id.ac.rekaptf.ui.theme.RekapSpacing
import id.ac.rekaptf.view.components.ErrorText
import id.ac.rekaptf.view.components.LabeledInput
import id.ac.rekaptf.view.components.PrimaryAction
import id.ac.rekaptf.view.components.Progress
import id.ac.rekaptf.viewmodel.AccountState
import id.ac.rekaptf.viewmodel.Message

@Composable
internal fun AccountScreen(
    state: AccountState,
    onEdit: () -> Unit,
    onGoogle: (GoogleIdentity) -> Unit,
    onGoogleLink: (String) -> Unit,
    onGoogleCancel: () -> Unit,
    onGoogleFailure: (Message) -> Unit,
) {
    var showPassword by remember { mutableStateOf(false) }
    var linkPassword by rememberSaveable { mutableStateOf("") }
    // Ketukan ganda tidak boleh membuka dua pemilih akun Google.
    var googleRequesting by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val error = state.error
    val sessionExpired = error?.text == R.string.error_session_expired

    val signIn: () -> Unit = {
        // Ketukan cepat hanya membuka satu pemilih; tanpa return berlabel.
        if (!googleRequesting) {
            googleRequesting = true
            focus.clearFocus()
            requestGoogleAccess(context, scope) { result ->
                googleRequesting = false
                when (result) {
                    is GoogleAccess.Granted -> onGoogle(result.identity)
                    is GoogleAccess.Failed -> onGoogleFailure(result.message)
                    GoogleAccess.Cancelled -> Unit
                }
            }
        }
    }

    val linkPrompt = state.linkPrompt
    // Footer Google hanya untuk layar Masuk normal; link, loading, dan sesi berakhir punya CTA sendiri.
    val showGoogleFooter = !state.busy && !sessionExpired && linkPrompt == null

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.radialGradient(
                listOf(RekapColor.Accent.copy(alpha = 0.09f), Color.Transparent),
                center = Offset.Zero,
            ))
            .padding(horizontal = RekapSpacing.Page),
    ) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(vertical = RekapSpacing.PageVertical),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = RekapSize.SignInWidth).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(RekapSpacing.Section),
                ) {
                    when {
                        state.busy && linkPrompt == null -> MasukLoadingState()
                        sessionExpired -> MasukSessionExpiredState(
                            enabled = !googleRequesting,
                            onSignIn = signIn,
                        )
                        else -> {
                            MasukHero()
                            if (linkPrompt != null) {
                                MasukLinkPanel(
                                    email = linkPrompt.email,
                                    linkPassword = linkPassword,
                                    onLinkPasswordChange = {
                                        linkPassword = it
                                        onEdit()
                                    },
                                    showPassword = showPassword,
                                    onTogglePassword = { showPassword = !showPassword },
                                    busy = state.busy,
                                    error = error,
                                    onConfirm = { onGoogleLink(linkPassword) },
                                    onCancel = {
                                        linkPassword = ""
                                        onGoogleCancel()
                                    },
                                )
                            } else {
                                MasukBenefits()
                                error?.let { MasukErrorPanel(it) }
                            }
                        }
                    }
                }
            }
        }
        if (showGoogleFooter) {
            GoogleSignInAction(
                enabled = !state.busy && !googleRequesting,
                onSignIn = signIn,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = RekapSize.SignInWidth)
                    .fillMaxWidth()
                    .padding(top = RekapSpacing.Section, bottom = RekapSpacing.PageVertical),
            )
        }
    }
}

@Composable
private fun MasukHero() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.app_name), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.auth_region),
            Modifier.background(RekapColor.InfoSurface, CircleShape)
                .padding(horizontal = RekapSpacing.Tight, vertical = RekapSpacing.Meta),
            style = MaterialTheme.typography.labelMedium,
        )
    }
    Column(
        Modifier.fillMaxWidth().background(RekapColor.Accent, RekapShape.Hero).padding(RekapSpacing.Section),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
    ) {
        Text(
            stringResource(R.string.auth_hero_headline),
            style = MaterialTheme.typography.displaySmall,
            color = RekapColor.OnPop,
            modifier = Modifier.semantics { heading() },
        )
        Row(
            Modifier.fillMaxWidth().background(RekapColor.Surface, RekapShape.Panel).padding(RekapSpacing.Card),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            Text(stringResource(R.string.auth_preview), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                color = RekapColor.Ink)
            val mint = RekapColor.Success
            val thickness = RekapSize.StrokeGlyphRegular
            Canvas(Modifier.weight(0.7f).height(RekapSize.IconHero)) {
                val line = Path().apply {
                    moveTo(0f, size.height * 0.85f)
                    lineTo(size.width * 0.24f, size.height * 0.48f)
                    lineTo(size.width * 0.42f, size.height * 0.65f)
                    lineTo(size.width * 0.7f, size.height * 0.23f)
                    lineTo(size.width * 0.83f, size.height * 0.36f)
                    lineTo(size.width, size.height * 0.08f)
                }
                drawPath(line, mint, style = Stroke(thickness.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun MasukBenefits() {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight)) {
        BenefitTile(stringResource(R.string.auth_scan_title), RekapColor.Sky, true, Modifier.weight(1f).fillMaxHeight())
        BenefitTile(stringResource(R.string.auth_report_title), RekapColor.Pink, false, Modifier.weight(1f).fillMaxHeight())
    }
}

@Composable
private fun BenefitTile(title: String, tint: Color, receipt: Boolean, modifier: Modifier) {
    Column(
        modifier.background(RekapColor.Surface, RekapShape.TransactionCard).padding(RekapSpacing.Card),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
    ) {
        val ink = RekapColor.OnPop
        Canvas(Modifier.size(RekapSize.IconBadge).background(tint, CircleShape).padding(RekapSpacing.BadgeHorizontal)) {
            val stroke = size.width / 11f
            if (receipt) {
                val path = Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.92f)
                    lineTo(size.width * 0.12f, size.height * 0.08f)
                    lineTo(size.width * 0.88f, size.height * 0.08f)
                    lineTo(size.width * 0.88f, size.height * 0.92f)
                    lineTo(size.width * 0.5f, size.height * 0.76f)
                    close()
                }
                drawPath(path, ink, style = Stroke(stroke))
                for (y in listOf(0.32f, 0.53f)) {
                    drawLine(ink, Offset(size.width * 0.3f, size.height * y), Offset(size.width * 0.7f, size.height * y), stroke)
                }
            } else {
                listOf(0.57f, 0.14f, 0.35f).forEachIndexed { index, start ->
                    val x = size.width * (0.2f + index * 0.3f)
                    drawLine(ink, Offset(x, size.height * start), Offset(x, size.height * 0.88f), stroke * 1.7f, StrokeCap.Round)
                }
            }
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = RekapColor.Ink)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MasukLoadingState() {
    Column(Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RekapShape.Panel,
            color = RekapColor.InfoSurface,
            contentColor = RekapColor.Ink,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(RekapSpacing.Section),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
            ) {
                Box(
                    Modifier.size(RekapSize.LoadingContainer).background(RekapColor.Background, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator(color = RekapColor.Accent)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
                ) {
                    Text(
                        stringResource(R.string.auth_loading_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.auth_loading_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RekapColor.MutedText,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** State sesi berakhir, bukan route baru; CTA tetap satu aksi Google. */
@Composable
private fun MasukSessionExpiredState(enabled: Boolean, onSignIn: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RekapShape.Panel,
            color = RekapColor.InfoSurface,
            contentColor = RekapColor.Ink,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(RekapSpacing.Section),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
            ) {
                Spacer(
                    Modifier.size(RekapSize.Touch, RekapSpacing.Micro)
                        .background(RekapColor.Accent, CircleShape),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
                ) {
                    Text(
                        stringResource(R.string.auth_session_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.auth_session_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RekapColor.MutedText,
                        textAlign = TextAlign.Center,
                    )
                }
                GoogleSignInAction(
                    enabled = enabled,
                    onSignIn = onSignIn,
                    modifier = Modifier.fillMaxWidth(),
                    showAccountNote = false,
                )
            }
        }
    }
}

/** Panel error inline; CTA Google yang sama menjadi jalur coba lagi. */
@Composable
private fun MasukErrorPanel(message: Message) {
    // Peringatan keluar akun bukan kegagalan masuk; jangan beri judul yang menyesatkan.
    val title = if (message.text == R.string.logout_revoke_unverified) {
        null
    } else {
        stringResource(R.string.auth_error_title)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RekapShape.Panel,
        color = RekapColor.DangerSurface,
        border = BorderStroke(RekapSize.StrokeHairline, RekapColor.DangerBorder),
        contentColor = RekapColor.Danger,
    ) {
        Column(
            Modifier.padding(RekapSpacing.Card),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.TextGap),
        ) {
            title?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.titleSmall,
                    color = RekapColor.Danger,
                )
            }
            ErrorText(message)
        }
    }
}

/** Form penautan akun lama; alur dan guard-nya tidak berubah. */
@Composable
private fun MasukLinkPanel(
    email: String,
    linkPassword: String,
    onLinkPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    busy: Boolean,
    error: Message?,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val passwordAction = stringResource(
        if (showPassword) R.string.hide_password_label else R.string.show_password_label,
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RekapShape.Panel,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(RekapSize.StrokeHairline, RekapColor.Outline),
    ) {
        Column(
            Modifier.padding(RekapSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Card),
        ) {
            Text(
                stringResource(R.string.google_link_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            if (busy) Progress()
            error?.let { ErrorText(it) }
            Text(
                stringResource(R.string.google_link_pending, email),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LabeledInput(
                value = linkPassword,
                onValueChange = onLinkPasswordChange,
                label = stringResource(R.string.google_link_password),
                enabled = !busy,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (!busy) onConfirm() }),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(
                        onClick = onTogglePassword,
                        enabled = !busy,
                        modifier = Modifier.semantics { contentDescription = passwordAction },
                    ) {
                        Text(stringResource(if (showPassword) R.string.hide_password else R.string.show_password))
                    }
                },
            )
            PrimaryAction(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy,
            ) {
                Text(stringResource(R.string.google_link_confirm))
            }
            TextButton(onClick = onCancel, enabled = !busy) {
                Text(stringResource(R.string.google_link_cancel))
            }
        }
    }
}
