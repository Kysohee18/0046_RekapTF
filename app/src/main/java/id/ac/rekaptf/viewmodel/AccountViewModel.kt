package id.ac.rekaptf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewModelScope
import id.ac.rekaptf.R
import id.ac.rekaptf.repository.AccountGateway
import id.ac.rekaptf.repository.RekapAccountGateway
import id.ac.rekaptf.repository.RekapRepository
import id.ac.rekaptf.service.ApiCode
import id.ac.rekaptf.service.ApiError
import id.ac.rekaptf.service.GoogleIdentity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Akun Google yang sudah dikenal backend tetapi belum tertaut ke akun RekapTF. */
internal data class GoogleLinkPrompt(val email: String)

internal data class AccountState(
    val businessName: String? = null,
    val busy: Boolean = false,
    val error: Message? = null,
    val linkPrompt: GoogleLinkPrompt? = null,
)

internal class AccountViewModel(
    internal val repository: RekapRepository = RekapRepository(),
    gateway: AccountGateway? = null,
) : ViewModel() {
    // Keep the authenticated graph across rotation, but discard all its tab models on logout.
    val sessionScreens = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    override fun onCleared() {
        sessionScreens.viewModelStore.clear()
    }

    private val account: AccountGateway = gateway ?: RekapAccountGateway(repository)
    private val _state = MutableStateFlow(AccountState())
    val state = _state.asStateFlow()

    /** Identitas Google disimpan hanya selama penautan belum selesai. */
    private var pendingGoogle: GoogleIdentity? = null

    /** Masuk atau membuat akun baru lewat identitas Google yang diverifikasi backend. */
    fun continueWithGoogle(identity: GoogleIdentity) {
        val current = _state.value
        if (current.busy || current.businessName != null) return
        pendingGoogle = identity
        _state.value = AccountState(busy = true)
        viewModelScope.launch {
            _state.value = try {
                AccountState(businessName = account.signInWithGoogle(identity.idToken))
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiError) {
                googleFailure(error, identity)
            } catch (error: Exception) {
                AccountState(error = error.toMessage(R.string.google_failed))
            }
        }
    }

    private fun googleFailure(error: ApiError, identity: GoogleIdentity): AccountState {
        val email = identity.email
        return when {
            // Akun RekapTF sudah ada: tawarkan penautan, identitas tetap disimpan.
            error.code == ApiCode.GoogleEmailTaken && !email.isNullOrBlank() ->
                AccountState(linkPrompt = GoogleLinkPrompt(email), error = Message(R.string.google_link_body))
            // Token ditolak backend: buang supaya pengguna memilih akun Google lagi.
            error.code == ApiCode.GoogleTokenInvalid || error.status == 401 -> {
                pendingGoogle = null
                AccountState(error = error.toMessage(R.string.google_link_token_expired))
            }
            // Gangguan jaringan: identitas tetap disimpan agar dapat dicoba ulang.
            else -> AccountState(error = error.toMessage(R.string.google_failed))
        }
    }

    /** Menautkan Google setelah pengguna memasukkan kata sandi akun RekapTF yang benar. */
    fun linkGoogle(password: String) {
        val current = _state.value
        val identity = pendingGoogle ?: return
        val prompt = current.linkPrompt ?: return
        if (current.busy) return
        if (password.isEmpty()) {
            _state.update { it.copy(error = Message(R.string.error_password_required)) }
            return
        }
        _state.value = current.copy(busy = true, error = null)
        viewModelScope.launch {
            _state.value = try {
                val business = account.linkGoogle(identity.idToken, prompt.email, password)
                // Token hanya dibuang setelah penautan benar-benar berhasil.
                pendingGoogle = null
                AccountState(businessName = business)
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiError) {
                linkFailure(error, prompt)
            } catch (error: Exception) {
                // Gangguan jaringan: identitas dan email dipertahankan untuk dicoba ulang.
                AccountState(linkPrompt = prompt, error = error.toMessage(R.string.google_link_body))
            }
        }
    }

    /**
     * Input yang masih bisa dikoreksi (terlalu panjang, kata sandi salah) mempertahankan
     * identitas dan form; hanya token yang ditolak backend yang dibuang.
     */
    private fun linkFailure(error: ApiError, prompt: GoogleLinkPrompt): AccountState = when (error.code) {
        ApiCode.GoogleTokenInvalid -> {
            pendingGoogle = null
            AccountState(error = error.toMessage(R.string.google_link_token_expired))
        }
        ApiCode.GoogleInputInvalid -> AccountState(
            linkPrompt = prompt,
            error = Message(R.string.google_link_input_invalid),
        )
        ApiCode.CredentialsInvalid -> AccountState(
            linkPrompt = prompt,
            error = Message(R.string.google_link_wrong_password),
        )
        // Akun ini tidak dapat ditautkan ke identitas tersebut; pengguna memilih akun lain.
        ApiCode.GoogleEmailMismatch -> {
            pendingGoogle = null
            AccountState(error = Message(R.string.google_link_email_mismatch))
        }
        ApiCode.GoogleAlreadyLinked -> {
            pendingGoogle = null
            AccountState(error = Message(R.string.google_already_linked))
        }
        else -> AccountState(linkPrompt = prompt, error = error.toMessage(R.string.google_link_body))
    }

    fun cancelGoogleLink() {
        pendingGoogle = null
        _state.update { it.copy(linkPrompt = null, error = null) }
    }

    /** Menampilkan kegagalan pemilih akun Google tanpa mengubah status sesi. */
    fun reportGoogleFailure(message: Message) {
        _state.update { it.copy(error = message) }
    }

    fun signOut() {
        val current = _state.value
        if (current.busy || current.businessName == null) return
        _state.value = AccountState(busy = true)
        sessionScreens.viewModelStore.clear()
        viewModelScope.launch {
            val warning = try {
                account.signOut()
                null
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                Message(R.string.logout_revoke_unverified)
            }
            _state.value = AccountState(error = warning)
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun sessionExpired() {
        if (_state.value.businessName != null) {
            sessionScreens.viewModelStore.clear()
            _state.value = AccountState(error = Message(R.string.error_session_expired))
        }
    }
}
