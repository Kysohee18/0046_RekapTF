package id.ac.rekaptf.service

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import id.ac.rekaptf.BuildConfig

/** Pemilih akun Google ditutup pengguna tanpa memilih akun. */
internal class GoogleSignInCancelled : Exception()

/** Perangkat atau build tidak siap menjalankan Masuk dengan Google. */
internal class GoogleSignInUnavailable(cause: Throwable? = null) : Exception(cause)

/** Pemilih akun gagal karena sebab lain; token tidak pernah disimpan di sini. */
internal class GoogleSignInFailed(cause: Throwable? = null) : Exception(cause)

/** Kredensial yang dikembalikan tidak dapat dibaca sebagai ID token Google. */
internal class GoogleSignInUnreadable(cause: Throwable? = null) : Exception(cause)

internal data class GoogleIdentity(val idToken: String, val email: String?)

internal object GoogleSignIn {
    fun configured(): Boolean = BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    /**
     * Meminta ID token Google lewat Credential Manager untuk tombol Masuk dengan Google.
     * Token hanya diteruskan ke pemanggil dan tidak dicatat ke log.
     */
    suspend fun requestIdToken(context: Context): GoogleIdentity {
        if (!configured()) throw GoogleSignInUnavailable()
        val manager = CredentialManager.create(context)
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val response = try {
            manager.getCredential(context, request)
        } catch (cancelled: GetCredentialCancellationException) {
            throw GoogleSignInCancelled()
        } catch (missing: NoCredentialException) {
            throw GoogleSignInUnavailable(missing)
        } catch (failure: GetCredentialException) {
            throw GoogleSignInFailed(failure)
        }
        return try {
            identityFrom(response.credential)
        } catch (unreadable: GoogleIdTokenParsingException) {
            throw GoogleSignInUnreadable(unreadable)
        } catch (broken: IllegalStateException) {
            throw GoogleSignInUnreadable(broken)
        }
    }

    private fun identityFrom(credential: androidx.credentials.Credential): GoogleIdentity = when {
        credential is GoogleIdTokenCredential -> GoogleIdentity(
            credential.idToken,
            credential.id.takeIf(String::isNotBlank),
        )
        credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
            val google = GoogleIdTokenCredential.createFrom(credential.data)
            GoogleIdentity(google.idToken, google.id.takeIf(String::isNotBlank))
        }
        else -> throw GoogleSignInUnreadable()
    }
}
