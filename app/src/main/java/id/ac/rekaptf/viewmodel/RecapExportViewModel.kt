package id.ac.rekaptf.viewmodel

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.rekaptf.R
import id.ac.rekaptf.modeldata.DateRange
import id.ac.rekaptf.modeldata.Recap
import id.ac.rekaptf.utils.RecapPdf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Identitas permintaan hasil rekap: rekap tersimpan atau periode terpakai, plus sinyal ledger saat dimuat. */
internal data class RecapRequest(
    val savedId: String?,
    val period: DateRange?,
    val ledger: Long,
    val walletId: String = "",
)

internal data class RecapExportState(
    val pending: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: Message? = null,
)

internal class RecapExportViewModel : ViewModel() {
    private var selected: Recap? = null
    private var selectedRequest: RecapRequest? = null
    private var selectedWalletLabel: String = ""
    private val status = MutableStateFlow(RecapExportState())
    val state = status.asStateFlow()

    fun prepare(recap: Recap, request: RecapRequest, walletLabel: String) {
        selected = recap
        selectedRequest = request
        selectedWalletLabel = walletLabel
        status.value = RecapExportState(pending = true)
    }

    fun abort(@StringRes message: Int) {
        selected = null
        selectedRequest = null
        selectedWalletLabel = ""
        status.value = RecapExportState(error = Message(message))
    }

    fun receive(uri: Uri?, pdf: RecapPdf, active: () -> Pair<Recap, RecapRequest>?) {
        val recap = selected
        val frozen = selectedRequest
        val walletLabel = selectedWalletLabel
        selected = null
        selectedRequest = null
        selectedWalletLabel = ""
        if (uri == null) {
            status.value = RecapExportState()
            return
        }
        // Hasil beku hanya boleh ditulis bila identitasnya sama dengan permintaan aktif saat ini.
        if (recap == null) {
            status.value = RecapExportState(error = Message(R.string.work_snapshot_lost_context))
            return
        }
        val current = active()
        if (frozen == null || frozen != current?.second || recap != current.first) {
            status.value = RecapExportState(error = Message(R.string.recap_export_stale))
            return
        }
        status.value = RecapExportState(saving = true)
        viewModelScope.launch {
            status.value = try {
                pdf.save(uri, recap, walletLabel)
                RecapExportState(saved = true)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                RecapExportState(error = Message(R.string.recap_pdf_save_error))
            }
        }
    }
}
