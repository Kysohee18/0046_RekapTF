package id.ac.rekaptf.repository

import id.ac.rekaptf.modeldata.DateRange
import id.ac.rekaptf.modeldata.Directory
import id.ac.rekaptf.modeldata.DirectoryEntry
import id.ac.rekaptf.modeldata.Income
import id.ac.rekaptf.modeldata.Recap
import id.ac.rekaptf.modeldata.SavedRecap
import id.ac.rekaptf.modeldata.Wallet
import id.ac.rekaptf.modeldata.mapObjects
import id.ac.rekaptf.modeldata.matches
import id.ac.rekaptf.modeldata.validField
import id.ac.rekaptf.ocr.EvidenceFields
import id.ac.rekaptf.service.ApiError
import id.ac.rekaptf.service.EvidenceUpload
import id.ac.rekaptf.service.RekapApi
import java.net.HttpURLConnection
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal class SessionExpired : Exception()

internal class RekapRepository {
    private val api = RekapApi()
    private val lock = Mutex()
    private var session: Session? = null
    private val revision = MutableStateFlow(0L)

    /** Sinyal sesi aktif; berubah setelah backend mengonfirmasi mutasi transaksi. */
    val ledgerRevision = revision.asStateFlow()

    private fun ledgerChanged() {
        revision.value += 1
    }

    /** Masuk dengan ID token Google; 409 berarti akun lama perlu penautan berpassword. */
    suspend fun signInWithGoogle(idToken: String): String = lock.withLock {
        val body = JSONObject().put("idToken", idToken)
        val signedIn = Session(api.request("POST", "/v1/auth/google", body = body))
        session = signedIn
        signedIn.businessName
    }

    /** Menautkan identitas Google ke akun RekapTF setelah kata sandi terbukti benar. */
    suspend fun linkGoogle(idToken: String, email: String, password: String): String = lock.withLock {
        val body = JSONObject()
            .put("idToken", idToken)
            .put("email", email.trim())
            .put("password", password)
        val linked = Session(api.request("POST", "/v1/auth/google/link", body = body))
        session = linked
        linked.businessName
    }

    suspend fun signOut() {
        val current = lock.withLock {
            val active = session
            session = null
            active
        } ?: return
        api.request("POST", "/v1/auth/logout", body = current.refreshBody())
    }

    suspend fun list(directory: Directory, query: String = ""): List<DirectoryEntry> {
        val encodedQuery = encode(query.trim())
        return authenticated("GET", "/v1/${directory.path}?q=$encodedQuery").decodeItems(::DirectoryEntry)
    }

    suspend fun entry(directory: Directory, id: String): DirectoryEntry =
        DirectoryEntry(authenticated("GET", itemPath(directory, id)))

    suspend fun save(directory: Directory, id: String?, name: String, note: String) {
        val body = JSONObject().put("name", name.trim()).put("note", note.trim())
        if (id == null) {
            authenticated("POST", "/v1/${directory.path}", body)
        } else {
            authenticated("PUT", itemPath(directory, id), body)
        }
    }

    suspend fun delete(directory: Directory, id: String) {
        authenticated("DELETE", itemPath(directory, id))
    }

    suspend fun isDemo(): Boolean = api.request("GET", "/health").getString("mode") == "demo"

    suspend fun extractEvidence(rawText: String): Income = Income(
        authenticated("POST", "/v1/drafts/extract-text", JSONObject().put("text", rawText)),
    )

    /** Menyimpan draf dari bidang ML Kit yang sudah valid tanpa memanggil AI. */
    suspend fun extractStructured(fields: EvidenceFields): Income = Income(
        authenticated(
            "POST", "/v1/drafts/structured",
            JSONObject()
                .put("amount", fields.amount)
                .put("paidOn", fields.paidOn)
                .put("payerName", fields.payerName)
                .put("reference", fields.reference)
                .put("type", "income"),
        ),
    )

    suspend fun extractEvidence(image: ByteArray, mimeType: String): Income = Income(
        authenticated("POST", "/v1/drafts/extract", upload = EvidenceUpload(image, mimeType)),
    )

    /** Meminta satu bidang yang belum terbaca dari potongan gambar. */
    suspend fun extractField(image: ByteArray, mimeType: String, field: String, context: String): JSONObject =
        authenticated(
            "POST", "/v1/drafts/extract-field",
            upload = EvidenceUpload(image, mimeType),
            fields = mapOf("field" to field, "context" to context),
        )

    suspend fun listIncome(drafts: Boolean, query: String = "", range: DateRange? = null): List<Income> {
        val dates = range?.let { "&from=${encode(it.from)}&to=${encode(it.to)}" }.orEmpty()
        val path = "/v1/${incomePath(drafts)}?q=${encode(query.trim())}$dates"
        return authenticated("GET", path).decodeItems(::Income)
    }

    suspend fun getIncome(drafts: Boolean, id: String): Income =
        Income(authenticated("GET", itemPath(incomePath(drafts), id)))

    suspend fun saveIncome(drafts: Boolean, income: Income): Income =
        Income(authenticated("PUT", itemPath(incomePath(drafts), income.id), income.fields()))
            .also { if (!drafts) ledgerChanged() }

    suspend fun createManualIncome(income: Income, requestId: String): Income =
        Income(authenticated("POST", "/v1/transactions", income.fields().put("requestId", requestId)))
            .also { ledgerChanged() }

    suspend fun deleteIncome(drafts: Boolean, id: String) {
        authenticated("DELETE", itemPath(incomePath(drafts), id))
        if (!drafts) ledgerChanged()
    }

    suspend fun confirmDraft(income: Income): Income =
        Income(authenticated("POST", itemPath("drafts", income.id) + "/confirm", income.fields()))
            .also { ledgerChanged() }

    suspend fun wallets(): List<Wallet> =
        authenticated("GET", "/v1/wallets").decodeItems(::Wallet)
            .sortedWith(compareBy<Wallet> { it.archived }.thenByDescending { it.isDefault }.thenBy { it.name })

    suspend fun saveWallet(id: String?, name: String, note: String, primary: Boolean, archive: Boolean) {
        val title = name.trim()
        require(title.isNotEmpty() && title.validField(120) && note.validField(1000))
        require(!archive || !primary)
        val body = JSONObject().put("name", title).put("note", note.trim())
        if (primary) body.put("isDefault", true)
        if (archive) body.put("archived", true)
        if (id == null) authenticated("POST", "/v1/wallets", body)
        else authenticated("PUT", itemPath("wallets", id), body)
        ledgerChanged()
    }

    suspend fun recap(range: DateRange, walletId: String = ""): Recap {
        require(range.valid)
        val wallet = if (walletId.isEmpty()) "" else "&walletId=" + encode(walletId)
        val response = authenticated("GET", "/v1/recap?from=${encode(range.from)}&to=${encode(range.to)}$wallet")
        return withContext(Dispatchers.Default) {
            Recap(response).also { require(it.matches(range, walletId)) }
        }
    }

    suspend fun savedRecaps(query: String = ""): List<SavedRecap> =
        authenticated("GET", "/v1/saved-recaps?q=${encode(query.trim())}").decodeItems(::SavedRecap)

    suspend fun savedRecap(id: String): SavedRecap = SavedRecap(authenticated("GET", itemPath("saved-recaps", id)))

    suspend fun saveRecap(recap: SavedRecap): SavedRecap = if (recap.id.isBlank()) {
        SavedRecap(authenticated("POST", "/v1/saved-recaps", recap.fields()))
    } else {
        SavedRecap(authenticated("PUT", itemPath("saved-recaps", recap.id), recap.fields()))
    }

    suspend fun deleteRecap(id: String) {
        authenticated("DELETE", itemPath("saved-recaps", id))
    }

    private suspend fun <T> JSONObject.decodeItems(transform: (JSONObject) -> T): List<T> =
        withContext(Dispatchers.Default) { mapObjects("items", transform) }

    private fun incomePath(drafts: Boolean): String = if (drafts) "drafts" else "transactions"

    private fun itemPath(directory: Directory, id: String): String =
        itemPath(directory.path, id)

    private fun itemPath(collection: String, id: String): String = "/v1/$collection/${encode(id)}"

    private fun encode(value: String): String = URLEncoder.encode(value, Charsets.UTF_8.name())

    private suspend fun authenticated(
        method: String,
        path: String,
        body: JSONObject? = null,
        upload: EvidenceUpload? = null,
        fields: Map<String, String> = emptyMap(),
    ): JSONObject =
        lock.withLock {
            val current = session ?: throw SessionExpired()
            try {
                return@withLock api.request(method, path, current.accessToken, body, upload, fields)
            } catch (error: ApiError) {
                if (error.status != HttpURLConnection.HTTP_UNAUTHORIZED) throw error
            }
            val updated = withContext(NonCancellable) {
                // A successful rotation must be kept even if its screen is left during the request.
                rejectExpiredSession {
                    Session(api.request("POST", "/v1/auth/refresh", body = current.refreshBody()))
                        .also { session = it }
                }
            }
            rejectExpiredSession { api.request(method, path, updated.accessToken, body, upload, fields) }
        }

    private suspend fun <T> rejectExpiredSession(action: suspend () -> T): T = try {
        action()
    } catch (error: ApiError) {
        if (error.status != HttpURLConnection.HTTP_UNAUTHORIZED) throw error
        session = null
        throw SessionExpired()
    }

    private data class Session(val accessToken: String, val refreshToken: String, val businessName: String) {
        constructor(json: JSONObject) : this(
            json.getString("accessToken"),
            json.getString("refreshToken"),
            json.getString("businessName"),
        )

        fun refreshBody(): JSONObject = JSONObject().put("refreshToken", refreshToken)
    }
}
