package id.ac.rekaptf.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import id.ac.rekaptf.R
import id.ac.rekaptf.data.GoogleIdentity
import id.ac.rekaptf.data.GoogleSignIn
import id.ac.rekaptf.data.GoogleSignInCancelled
import id.ac.rekaptf.data.GoogleSignInFailed
import id.ac.rekaptf.data.GoogleSignInUnavailable
import id.ac.rekaptf.data.GoogleSignInUnreadable
import id.ac.rekaptf.ui.components.Message
import id.ac.rekaptf.ui.components.theme.RekapColor
import id.ac.rekaptf.ui.components.theme.RekapShape
import id.ac.rekaptf.ui.components.theme.RekapSize
import id.ac.rekaptf.ui.components.theme.RekapSpacing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Hasil pemilih akun Google yang diteruskan ke ViewModel akun. */
internal sealed interface GoogleAccess {
    data class Granted(val identity: GoogleIdentity) : GoogleAccess
    data object Cancelled : GoogleAccess
    data class Failed(val message: Message) : GoogleAccess
}

/**
 * Menjalankan pemilih akun Google dari coroutine pemanggil lalu melaporkan hasilnya.
 * Pembatalan tidak dianggap kesalahan dan tidak menampilkan pesan.
 */
internal fun requestGoogleAccess(
    context: android.content.Context,
    scope: CoroutineScope,
    onResult: (GoogleAccess) -> Unit,
) {
    scope.launch {
        val result = try {
            GoogleAccess.Granted(GoogleSignIn.requestIdToken(context))
        } catch (cancelled: CancellationException) {
            // Layar tidak menganggap pembatalan sebagai kegagalan; reset penjaga ketukan ganda.
            onResult(GoogleAccess.Cancelled)
            throw cancelled
        } catch (cancelled: GoogleSignInCancelled) {
            GoogleAccess.Cancelled
        } catch (unavailable: GoogleSignInUnavailable) {
            GoogleAccess.Failed(Message(R.string.google_unavailable))
        } catch (unreadable: GoogleSignInUnreadable) {
            GoogleAccess.Failed(Message(R.string.google_credential_unreadable))
        } catch (failed: GoogleSignInFailed) {
            GoogleAccess.Failed(Message(R.string.google_failed))
        } catch (unexpected: Exception) {
            // Jangan biarkan penjaga ketukan ganda tertahan bila pemilih melempar galat tak terduga.
            GoogleAccess.Failed(Message(R.string.google_failed))
        }
        onResult(result)
    }
}

/** Tombol utama Masuk dengan Google beserta catatan pemakaian akun. */
@Composable
internal fun GoogleSignInAction(
    enabled: Boolean,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    showAccountNote: Boolean = true,
) {
    val configured = GoogleSignIn.configured()
    val note = when {
        // Alasan tombol nonaktif harus tetap terlihat di semua state, termasuk sesi berakhir.
        !configured -> R.string.google_not_configured
        showAccountNote -> R.string.google_sign_in_note
        else -> null
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        Button(
            onClick = onSignIn,
            modifier = Modifier.fillMaxWidth().heightIn(min = RekapSize.Touch),
            enabled = enabled && configured,
            shape = RekapShape.Badge,
            border = BorderStroke(RekapSize.StrokeHairline, RekapColor.Outline),
            colors = ButtonDefaults.buttonColors(
                containerColor = RekapColor.Ink,
                contentColor = RekapColor.OnPop,
                disabledContainerColor = RekapColor.Ink,
                disabledContentColor = RekapColor.PopMuted,
            ),
            contentPadding = PaddingValues(horizontal = RekapSpacing.Auth, vertical = RekapSpacing.ActionVertical),
        ) {
            // Ikon resmi berwarna: jangan ditintai, dan jangan dibacakan terpisah oleh TalkBack.
            Icon(
                painter = painterResource(R.drawable.ic_google_g),
                contentDescription = null,
                modifier = Modifier.size(RekapSize.IconSmall),
                tint = Color.Unspecified,
            )
            Spacer(Modifier.width(RekapSpacing.Tight))
            Text(
                stringResource(R.string.google_sign_in),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        note?.let {
            Text(
                stringResource(it),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
