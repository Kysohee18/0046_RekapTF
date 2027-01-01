package id.ac.rekaptf.viewmodel

import id.ac.rekaptf.R
import id.ac.rekaptf.repository.AccountGateway
import id.ac.rekaptf.service.ApiCode
import id.ac.rekaptf.service.ApiError
import id.ac.rekaptf.service.GoogleIdentity
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class AccountViewModelGoogleTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var gateway: FakeGateway

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        gateway = FakeGateway()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** Akun lama lalu kata sandi salah: identitas Google harus tetap ada untuk dicoba ulang. */
    @Test
    fun wrongPasswordKeepsIdentityAndRetrySucceeds() = runTest(dispatcher) {
        val model = AccountViewModel(gateway = gateway)
        gateway.signInFailure = ApiError(409, "Email ini sudah terdaftar.", ApiCode.GoogleEmailTaken)
        model.continueWithGoogle(GoogleIdentity("token-google", "pemilik@example.test"))
        assertEquals("pemilik@example.test", model.state.value.linkPrompt?.email)

        gateway.linkFailure = ApiError(401, "Email atau kata sandi salah.", ApiCode.CredentialsInvalid)
        model.linkGoogle("salah-sekali")
        assertNotNull("identitas Google harus dipertahankan", model.state.value.linkPrompt)
        assertEquals(R.string.google_link_wrong_password, model.state.value.error?.text)

        gateway.linkFailure = null
        model.linkGoogle("fixture-123")
        assertEquals("Usaha Google", model.state.value.businessName)
        assertNull(model.state.value.linkPrompt)
        assertEquals(
            listOf("token-google" to "salah-sekali", "token-google" to "fixture-123"),
            gateway.links,
        )

        // Setelah berhasil token dibuang: percobaan berikutnya tidak memanggil backend.
        model.linkGoogle("fixture-123")
        assertEquals(2, gateway.links.size)
    }

    /** Jaringan terputus tidak boleh membuang identitas, pengguna cukup menekan lagi. */
    @Test
    fun networkFailureKeepsIdentityForRetry() = runTest(dispatcher) {
        val model = AccountViewModel(gateway = gateway)
        gateway.signInFailure = ApiError(409, "Email ini sudah terdaftar.", ApiCode.GoogleEmailTaken)
        model.continueWithGoogle(GoogleIdentity("token-google", "pemilik@example.test"))

        gateway.linkFailure = IOException("jaringan terputus")
        model.linkGoogle("fixture-123")
        assertNotNull(model.state.value.linkPrompt)

        gateway.linkFailure = null
        model.linkGoogle("fixture-123")
        assertEquals("Usaha Google", model.state.value.businessName)
    }

    /** Token yang ditolak backend harus dibuang agar pemilih akun Google dapat dijalankan lagi. */
    @Test
    fun rejectedTokenDropsIdentitySoAccountPickerCanRunAgain() = runTest(dispatcher) {
        val model = AccountViewModel(gateway = gateway)
        gateway.signInFailure = ApiError(409, "Email ini sudah terdaftar.", ApiCode.GoogleEmailTaken)
        model.continueWithGoogle(GoogleIdentity("token-lama", "pemilik@example.test"))

        gateway.linkFailure = ApiError(400, "Token Google tidak valid atau sudah kedaluwarsa.", ApiCode.GoogleTokenInvalid)
        model.linkGoogle("fixture-123")
        assertNull(model.state.value.linkPrompt)
        assertEquals(R.string.google_link_token_expired, model.state.value.error?.text)

        model.linkGoogle("fixture-123")
        assertEquals(1, gateway.links.size)

        // Pengguna memilih akun lagi; token baru dipakai apa adanya.
        gateway.signInFailure = null
        model.continueWithGoogle(GoogleIdentity("token-baru", "pemilik@example.test"))
        assertEquals("Usaha Google", model.state.value.businessName)
        assertEquals("token-baru", gateway.lastGoogleToken)
    }

    /** Input di atas batas dapat dikoreksi: form dan identitas dipertahankan sampai berhasil. */
    @Test
    fun overLimitInputKeepsFormAndRetrySucceeds() = runTest(dispatcher) {
        val model = AccountViewModel(gateway = gateway)
        gateway.signInFailure = ApiError(409, "Email ini sudah terdaftar.", ApiCode.GoogleEmailTaken)
        model.continueWithGoogle(GoogleIdentity("token-google", "pemilik@example.test"))

        gateway.linkFailure = ApiError(400, "Data penautan Google tidak valid.", ApiCode.GoogleInputInvalid)
        model.linkGoogle("a".repeat(73))
        assertNotNull("form penautan harus tetap terbuka", model.state.value.linkPrompt)
        assertEquals(R.string.google_link_input_invalid, model.state.value.error?.text)

        gateway.linkFailure = null
        model.linkGoogle("fixture-123")
        assertNull(model.state.value.linkPrompt)
        assertEquals("Usaha Google", model.state.value.businessName)
        assertEquals(2, gateway.links.size)
    }

    private class FakeGateway : AccountGateway {
        var signInFailure: Exception? = null
        var linkFailure: Exception? = null
        var lastGoogleToken: String? = null
        val links = mutableListOf<Pair<String, String>>()

        override suspend fun signInWithGoogle(idToken: String): String {
            signInFailure?.let { throw it }
            lastGoogleToken = idToken
            return "Usaha Google"
        }

        override suspend fun linkGoogle(idToken: String, email: String, password: String): String {
            links += idToken to password
            linkFailure?.let { throw it }
            return "Usaha Google"
        }

        override suspend fun signOut() = Unit
    }
}
