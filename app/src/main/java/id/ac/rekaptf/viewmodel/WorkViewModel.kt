package id.ac.rekaptf.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.rekaptf.repository.SessionExpired
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class WorkState(
    val loading: Boolean = false,
    val busy: Boolean = false,
    val value: Any? = null,
    val error: Message? = null,
    /** Identitas permintaan yang menghasilkan [value]; hanya terisi bila pemuatan berhasil. */
    val tag: Any? = null,
)

internal sealed interface WorkOutcome {
    data class Draft(val id: String) : WorkOutcome
    data class Confirmed(val id: String) : WorkOutcome
    data object Back : WorkOutcome
}

internal class WorkViewModel(private val onExpired: () -> Unit) : ViewModel() {
    private val mutable = MutableStateFlow(WorkState())
    val state = mutable.asStateFlow()
    private val completed = MutableStateFlow<WorkOutcome?>(null)
    val outcome = completed.asStateFlow()
    private var loading: Job? = null
    private var action: Job? = null
    private var loadId = 0
    private var pendingTab: Any? = null

    // One result per navigation entry. Never reuse results for another query or date range.
    fun <T : Any> loadTab(@StringRes fallback: Int, key: Any, task: suspend () -> T) {
        if (pendingTab == key && loading?.isActive == true) return
        pendingTab = key
        val previous = mutable.value
        if (previous.value != null && previous.tag == key && previous.error == null) {
            refresh(fallback, key, background = true, task = task)
        } else {
            load(fallback, key, task)
        }
    }

    fun <T : Any> load(@StringRes fallback: Int, tag: Any? = null, task: suspend () -> T) {
        if (mutable.value.busy || completed.value != null) return
        val id = ++loadId
        loading?.cancel()
        mutable.value = WorkState(loading = true)
        loading = viewModelScope.launch {
            val value = try {
                task()
            } catch (error: CancellationException) {
                throw error
            } catch (error: SessionExpired) {
                onExpired()
                return@launch
            } catch (error: Exception) {
                if (id == loadId) mutable.value = WorkState(error = error.toMessage(fallback))
                return@launch
            }
            // Permintaan yang sudah digantikan tidak boleh menimpa hasil terbaru.
            if (id == loadId) mutable.value = WorkState(value = value, tag = tag)
        }
    }

    /**
     * Menyegarkan hasil tanpa mengosongkan nilai lama. Nilai lama tetap tampil selama
     * pemuatan berjalan dan tetap ada bila penyegaran gagal, sehingga layar tidak
     * menampilkan hasil kosong sebagai pengganti kegagalan.
     */
    fun <T : Any> refresh(
        @StringRes fallback: Int,
        tag: Any? = null,
        background: Boolean = false,
        task: suspend () -> T,
    ) {
        if (mutable.value.busy) return
        val previous = mutable.value
        val id = ++loadId
        loading?.cancel()
        if (!background) mutable.value = previous.copy(loading = true, error = null)
        loading = viewModelScope.launch {
            val value = try {
                task()
            } catch (error: CancellationException) {
                throw error
            } catch (error: SessionExpired) {
                onExpired()
                return@launch
            } catch (error: Exception) {
                if (id == loadId) {
                    // Nilai lama tetap tampil, tetapi tanpa identitas: hasil ini belum lulus untuk permintaan aktif.
                    val message = error.toMessage(fallback)
                    mutable.value = if (background) WorkState(error = message)
                    else previous.copy(loading = false, error = message, tag = null)
                }
                return@launch
            }
            if (id == loadId) mutable.value = WorkState(value = value, tag = tag)
        }
    }

    fun act(@StringRes fallback: Int, task: suspend () -> WorkOutcome) {
        if (mutable.value.busy || completed.value != null) return
        mutable.value = mutable.value.copy(busy = true, error = null)
        action = viewModelScope.launch {
            try {
                completed.value = task()
                mutable.value = mutable.value.copy(busy = false)
            } catch (error: CancellationException) {
                mutable.value = mutable.value.copy(busy = false)
                throw error
            } catch (error: SessionExpired) {
                mutable.value = mutable.value.copy(busy = false)
                onExpired()
            } catch (error: Exception) {
                mutable.value = mutable.value.copy(busy = false, error = error.toMessage(fallback))
            }
        }
    }

    fun consumeOutcome(expected: WorkOutcome): Boolean = completed.compareAndSet(expected, null)

    fun cancel() {
        action?.cancel()
    }

    fun clearError() {
        mutable.value = mutable.value.copy(error = null)
    }
}
