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
    var linkPassword by rememberSaveable { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current

    FormPage {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
        PageTitle(stringResource(R.string.account_continue_title))
        Text(
            stringResource(R.string.account_continue_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.busy) Progress()
        state.error?.let { ErrorText(it) }

        val linkPrompt = state.linkPrompt
        if (linkPrompt != null) {
            Column(verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small)) {
                Text(
                    stringResource(R.string.google_link_pending, linkPrompt.email),
                    style = MaterialTheme.typography.bodyMedium,
                )
                LabeledInput(
                    value = linkPassword,
                    onValueChange = { linkPassword = it; onEdit() },
                    label = stringResource(R.string.google_link_password),
                    enabled = !state.busy,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onGoogleLink(linkPassword) }),
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                )
                PrimaryAction(
                    onClick = { focus.clearFocus(); onGoogleLink(linkPassword) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.busy,
                ) {
                    Text(stringResource(R.string.google_link_confirm))
                }
                TextButton(
                    onClick = { linkPassword = ""; onGoogleCancel() },
                    enabled = !state.busy,
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Text(stringResource(R.string.google_link_cancel))
                }
            }
        } else {
            GoogleSignInAction(
                enabled = !state.busy,
                onSignIn = {
                    focus.clearFocus()
                    requestGoogleAccess(context, scope) { result ->
                        when (result) {
                            is GoogleAccess.Granted -> onGoogle(result.identity)
                            is GoogleAccess.Failed -> onGoogleFailure(result.message)
                            GoogleAccess.Cancelled -> Unit
                        }
                    }
                },
                modifier = Modifier.padding(top = RekapSpacing.Small),
            )
        }
    }
}
