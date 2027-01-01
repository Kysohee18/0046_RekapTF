package id.ac.rekaptf.viewmodel

import androidx.annotation.StringRes
import id.ac.rekaptf.R
import id.ac.rekaptf.ocr.EvidenceError
import id.ac.rekaptf.ocr.SupportedEvidenceKind
import id.ac.rekaptf.service.ApiError
import id.ac.rekaptf.service.InvalidEndpoint
import id.ac.rekaptf.utils.SnapshotError
import java.io.IOException
import org.json.JSONException

internal data class Message(
    @StringRes val text: Int,
    val detail: String? = null,
    val httpStatus: Int? = null,
    val evidenceKind: SupportedEvidenceKind? = null,
)

internal fun Exception.toMessage(@StringRes fallback: Int): Message = when (this) {
    is ApiError -> Message(fallback, detail, httpStatus = status)
    is InvalidEndpoint -> Message(R.string.error_api_config)
    is EvidenceError -> Message(text, evidenceKind = knownKind)
    is SnapshotError -> Message(text)
    is IOException -> Message(R.string.error_network)
    is JSONException -> Message(R.string.error_server_response)
    else -> Message(fallback)
}
