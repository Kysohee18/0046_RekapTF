package id.ac.rekaptf.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.rekaptf.BuildConfig
import id.ac.rekaptf.R
import id.ac.rekaptf.ocr.EvidenceError
import id.ac.rekaptf.ocr.EvidenceReader
import id.ac.rekaptf.ocr.SupportedEvidenceKind
import id.ac.rekaptf.repository.RekapRepository
import id.ac.rekaptf.repository.SessionExpired
import id.ac.rekaptf.service.ApiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal const val MaxEvidenceImages = 10

internal enum class BatchResult { Pending, Processing, Saved, Unreadable, Unknown, NoText, Unsupported, ReadingAi }

internal data class AiSelection(val index: Int, val kind: SupportedEvidenceKind)

internal data class BatchImage(
    val uri: Uri,
    val result: BatchResult = BatchResult.Pending,
    /** ID draf yang dibuat untuk gambar ini; terisi bila hasil = Saved. */
    val draftId: String? = null,
    val evidenceKind: SupportedEvidenceKind? = null,
)

internal data class EvidenceBatchState(
    val items: List<BatchImage> = emptyList(),
    val busy: Boolean = false,
    val stopping: Boolean = false,
    val reading: AiSelection? = null,
) {
    val started: Boolean get() = items.any { it.result != BatchResult.Pending }
}

internal class EvidenceBatchViewModel : ViewModel() {
    private val mutable = MutableStateFlow(EvidenceBatchState())
    val state = mutable.asStateFlow()

    fun setSelection(uris: List<Uri>) {
        if (mutable.value.busy || uris.size > MaxEvidenceImages) return
        mutable.value = EvidenceBatchState(items = uris.distinct().map { BatchImage(it) })
    }

    fun process(reader: EvidenceReader, repository: RekapRepository, onExpired: () -> Unit, ai: AiSelection? = null) {
        val current = mutable.value
        if (!BuildConfig.REKAP_LOCAL_OCR || current.busy) return
        val pending = if (ai == null) {
            current.items.indices.filter { current.items[it].result == BatchResult.Pending }
        } else {
            if (current.items.getOrNull(ai.index)?.result != BatchResult.NoText) return
            listOf(ai.index)
        }
        if (pending.isEmpty()) return
        mutable.value = current.copy(busy = true, reading = ai)
        viewModelScope.launch {
            try {
                for (index in pending) {
                    if (mutable.value.stopping) break
                    val uri = current.items[index].uri
                    mark(index, if (ai == null) BatchResult.Processing else BatchResult.ReadingAi)
                    try {
                        val saved = if (ai == null) reader.extract(uri, repository)
                            else reader.extractImage(uri, repository)
                        mark(index, BatchResult.Saved, saved.id)
                    } catch (error: CancellationException) {
                        mark(index, BatchResult.Unknown)
                        throw error
                    } catch (_: SessionExpired) {
                        mark(index, BatchResult.Unknown)
                        onExpired()
                        break
                    } catch (error: EvidenceError) {
                        mark(index, when (error.text) {
                            R.string.evidence_no_text, R.string.evidence_ai_required -> BatchResult.NoText
                            R.string.evidence_unsupported_error -> BatchResult.Unsupported
                            else -> BatchResult.Unreadable
                        }, evidenceKind = error.knownKind)
                    } catch (error: ApiError) {
                        // A rejected image has no draft. Do not retry an ambiguous write automatically.
                        if (error.status in setOf(400, 413, 415, 422, 502, 503)) {
                            mark(index, BatchResult.Unreadable)
                        } else {
                            mark(index, BatchResult.Unknown)
                            break
                        }
                    } catch (_: Exception) {
                        // The server may have stored the draft before its response was lost.
                        mark(index, BatchResult.Unknown)
                        break
                    }
                }
            } finally {
                mutable.value = mutable.value.copy(busy = false, stopping = false, reading = null)
            }
        }
    }

    fun stopAfterCurrent() {
        if (mutable.value.busy) mutable.value = mutable.value.copy(stopping = true)
    }

    private fun mark(index: Int, result: BatchResult, draftId: String? = null, evidenceKind: SupportedEvidenceKind? = null) {
        val current = mutable.value
        val items = current.items.toMutableList()
        items[index] = items[index].copy(result = result, draftId = draftId ?: items[index].draftId, evidenceKind = evidenceKind)
        mutable.value = current.copy(items = items)
    }
}
