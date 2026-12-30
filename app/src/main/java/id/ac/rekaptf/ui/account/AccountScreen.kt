package id.ac.rekaptf.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import id.ac.rekaptf.data.GoogleIdentity
import id.ac.rekaptf.ui.components.ErrorText
import id.ac.rekaptf.ui.components.LabeledInput
import id.ac.rekaptf.ui.components.Message
import id.ac.rekaptf.ui.components.PrimaryAction
import id.ac.rekaptf.ui.components.Progress
import id.ac.rekaptf.ui.components.theme.RekapColor
import id.ac.rekaptf.ui.components.theme.RekapShape
import id.ac.rekaptf.ui.components.theme.RekapSize
import id.ac.rekaptf.ui.components.theme.RekapSpacing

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
