package id.ac.rekaptf.service

import id.ac.rekaptf.BuildConfig
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal class ApiError(val status: Int, val detail: String?, val code: String? = null) : IOException()
internal class InvalidEndpoint : IOException()
internal data class EvidenceUpload(val bytes: ByteArray, val mimeType: String)

internal class RekapApi {
    suspend fun request(
        method: String,
        path: String,
        token: String? = null,
        body: JSONObject? = null,
        upload: EvidenceUpload? = null,
        fields: Map<String, String> = emptyMap(),
    ): JSONObject = withContext(Dispatchers.IO) {
        val connection = (endpoint(path).toURL().openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 12_000
            readTimeout = if (path.startsWith("/v1/drafts/extract")) 65_000 else 20_000
            instanceFollowRedirects = false
            useCaches = false
            setRequestProperty("Accept", "application/json")
            token?.let { setRequestProperty("Authorization", "Bearer $it") }
        }
        try {
            if (body != null) {
                val bytes = body.toString().toByteArray(Charsets.UTF_8)
                connection.doOutput = true
                connection.setFixedLengthStreamingMode(bytes.size)
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(bytes) }
            } else if (upload != null) {
                connection.sendEvidence(upload, fields)
            }

            val status = connection.responseCode
            if (status !in 200..299) {
                val failure = connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                    val text = CharArray(4096)
                    val count = reader.read(text, 0, text.size)
                    if (count < 0) null else runCatching { JSONObject(String(text, 0, count)) }.getOrNull()
                }
                // Kode dipakai untuk membedakan penyebab kegagalan tanpa membaca pesan.
                val code = failure?.optString("code")?.trim()?.takeIf(String::isNotEmpty)
                val message = failure?.optString("message")?.trim()?.take(400)?.takeIf(String::isNotEmpty)
                throw ApiError(status, message, code)
            }
            if (status == HttpURLConnection.HTTP_NO_CONTENT) {
                JSONObject()
            } else {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun HttpURLConnection.sendEvidence(upload: EvidenceUpload, fields: Map<String, String>) {
        val boundary = UUID.randomUUID().toString()
        val ext = if (upload.mimeType == "image/png") "png" else "jpg"
        val chunks = mutableListOf<ByteArray>()
        for ((name, value) in fields) {
            chunks += ("--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"$name\"\r\n\r\n" +
                value + "\r\n").toByteArray()
        }
        chunks += ("--$boundary\r\n" +
            "Content-Disposition: form-data; name=\"image\"; filename=\"bukti.$ext\"\r\n" +
            "Content-Type: ${upload.mimeType}\r\n\r\n").toByteArray()
        chunks += upload.bytes
        chunks += "\r\n--$boundary--\r\n".toByteArray()
        doOutput = true
        setFixedLengthStreamingMode(chunks.sumOf { it.size })
        setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        outputStream.use { output -> chunks.forEach(output::write) }
    }

    private fun endpoint(path: String): URI {
        val base = runCatching { URI(BuildConfig.API_BASE_URL) }.getOrNull() ?: throw InvalidEndpoint()
        val localDebug = BuildConfig.DEBUG && base.scheme == "http" && base.host in LocalHosts
        if ((!localDebug && base.scheme != "https") || base.host == null ||
            base.userInfo != null || !base.path.isNullOrEmpty() || base.query != null || base.fragment != null
        ) {
            throw InvalidEndpoint()
        }
        return base.resolve(path)
    }

    private companion object {
        val LocalHosts = setOf("10.0.2.2", "127.0.0.1")
    }
}

/** Kode kegagalan yang dikirim backend; harus sama dengan `catatan` di backend/main.go. */
internal object ApiCode {
    const val GoogleNotConfigured = "google_not_configured"
    const val GoogleTokenInvalid = "google_token_invalid"
    const val GoogleUnavailable = "google_unavailable"
    const val GoogleInputInvalid = "google_input_invalid"
    const val GoogleEmailTaken = "email_registered"
    const val CredentialsInvalid = "credentials_invalid"
    const val GoogleEmailMismatch = "google_email_mismatch"
    const val GoogleAlreadyLinked = "google_already_linked"
    const val BusinessNameInvalid = "business_name_invalid"
}
