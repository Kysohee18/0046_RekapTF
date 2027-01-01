package id.ac.rekaptf.view.wallet

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.rekaptf.R
import id.ac.rekaptf.modeldata.Wallet
import id.ac.rekaptf.modeldata.validField
import id.ac.rekaptf.repository.RekapRepository
import id.ac.rekaptf.view.components.ActionRow
import id.ac.rekaptf.view.components.ChoiceField
import id.ac.rekaptf.view.components.FormPage
import id.ac.rekaptf.view.components.LabeledInput
import id.ac.rekaptf.view.components.PageTitle
import id.ac.rekaptf.view.components.PrimaryAction
import id.ac.rekaptf.view.components.ScreenBar
import id.ac.rekaptf.view.components.SecondaryAction
import id.ac.rekaptf.view.components.WorkFeedback
import id.ac.rekaptf.view.components.WorkOutcomeEffect
import id.ac.rekaptf.view.components.tabContentOnResume
import id.ac.rekaptf.view.components.workModel
import id.ac.rekaptf.viewmodel.WorkOutcome
import id.ac.rekaptf.viewmodel.WorkViewModel

@Composable
internal fun Wallet.caption(): String = when {
    archived -> stringResource(R.string.wallet_archived_name, name)
    isDefault -> stringResource(R.string.wallet_main_name, name)
    else -> name
}

@Composable
internal fun WalletChoice(
    wallets: List<Wallet>, selected: String, enabled: Boolean, all: Boolean, onSelect: (String) -> Unit,
) {
    val options = if (all) listOf(Wallet("", stringResource(R.string.wallet_all))) + wallets else wallets
    val title = options.firstOrNull { it.id == selected }?.caption() ?: stringResource(R.string.wallet_invalid)
    ChoiceField(stringResource(R.string.wallet_label), title, options, enabled, { it.caption() }) {
        onSelect(it.id)
    }
}

private data class WalletList(val items: List<Wallet>)

@Composable
internal fun WalletRoute(
    repository: RekapRepository, onExpired: () -> Unit, onBack: () -> Unit,
    onEdit: (String) -> Unit, onHistory: (String) -> Unit,
) {
    val model = workModel(onExpired)
    val load = { model.load(R.string.work_error_load) { WalletList(repository.wallets()) } }
    val state = model.tabContentOnResume(load)
    FormPage {
        ScreenBar(onBack)
        PageTitle(stringResource(R.string.wallet_title))
        WorkFeedback(state, retry = load)
        val data = state.value as? WalletList ?: return@FormPage
        PrimaryAction(onClick = { onEdit("new") }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.wallet_new))
        }
        data.items.forEach { wallet ->
            key(wallet.id) {
                ActionRow(
                    label = wallet.name,
                    detail = stringResource(when {
                        wallet.archived -> R.string.wallet_archived
                        wallet.isDefault -> R.string.wallet_primary
                        else -> R.string.wallet_active
                    }),
                    onClick = { onEdit(wallet.id) },
                )
                SecondaryAction(onClick = { onHistory(wallet.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.wallet_history))
                }
            }
        }
    }
}

@Composable
internal fun WalletEditorRoute(
    repository: RekapRepository, id: String?, onExpired: () -> Unit, onBack: () -> Unit,
) {
    val model = workModel(onExpired)
    val state by model.state.collectAsStateWithLifecycle()
    val load = {
        model.load(R.string.work_error_load) {
            val list = repository.wallets()
            require(id == null || list.any { it.id == id })
            WalletList(list)
        }
    }
    LaunchedEffect(id) { if (state.value == null && !state.loading) load() }
    WorkOutcomeEffect(model) { onBack() }
    BackHandler(enabled = state.busy) {}
    FormPage {
        val wallets = (state.value as? WalletList)?.items
        val current = wallets?.firstOrNull { it.id == id } ?: Wallet("", "")
        val nameState = if (wallets != null) rememberSaveable(id) { mutableStateOf(current.name) } else null
        val noteState = if (wallets != null) rememberSaveable(id) { mutableStateOf(current.note) } else null
        ScreenBar(
            onBack, enabled = !state.busy,
            unsavedChanges = wallets != null && (nameState?.value != current.name || noteState?.value != current.note),
        )
        PageTitle(stringResource(if (id == null) R.string.wallet_new else R.string.wallet_edit))
        WorkFeedback(state, retry = if (state.value == null) load else null)
        val list = wallets ?: return@FormPage
        var name by requireNotNull(nameState)
        var note by requireNotNull(noteState)
        var error by remember { mutableStateOf<Int?>(null) }
        var archive by rememberSaveable { mutableStateOf(false) }
        val enabled = !state.busy && !current.archived
        fun submit(primary: Boolean = false, archived: Boolean = false) {
            val title = name.trim()
            error = when {
                title.isBlank() || !title.validField(120) ||
                    (title != current.name && list.any { it.id != id && it.name.equals(title, ignoreCase = true) }) -> R.string.wallet_invalid_name
                !note.validField(1000) -> R.string.form_length_error
                else -> null
            }
            if (error != null || !enabled) return
            model.act(R.string.work_error_save) {
                repository.saveWallet(id, title, note, primary, archived)
                WorkOutcome.Back
            }
        }
        LabeledInput(name, { name = it; error = null }, stringResource(R.string.wallet_name),
            Modifier.fillMaxWidth(), enabled = enabled, singleLine = true)
        LabeledInput(note, { note = it; error = null }, stringResource(R.string.work_note),
            Modifier.fillMaxWidth(), enabled = enabled, minLines = 2)
        error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        if (current.archived) {
            Text(stringResource(R.string.wallet_archive_hint))
            return@FormPage
        }
        PrimaryAction(onClick = { submit() }, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.save))
        }
        if (current.isDefault) Text(stringResource(R.string.wallet_primary_hint))
        else {
            SecondaryAction(onClick = { submit(primary = true) }, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.wallet_set_primary))
            }
            if (id != null) TextButton(onClick = { archive = true }, enabled = enabled) {
                Text(stringResource(R.string.wallet_archive), color = MaterialTheme.colorScheme.error)
            }
        }
        if (archive) AlertDialog(
            onDismissRequest = { archive = false },
            title = { Text(stringResource(R.string.wallet_archive)) },
            text = { Text(stringResource(R.string.wallet_archive_hint)) },
            confirmButton = { TextButton(onClick = { archive = false; submit(archived = true) }) {
                Text(stringResource(R.string.wallet_archive))
            } },
            dismissButton = { TextButton(onClick = { archive = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
internal fun RecapWalletFilter(
    repository: RekapRepository, onExpired: () -> Unit, selected: String,
    enabled: Boolean, onSelect: (String, String) -> Unit,
) {
    val model: WorkViewModel = viewModel(key = "recap-wallets", factory = viewModelFactory {
        initializer { WorkViewModel(onExpired) }
    })
    val load = { model.loadTab(R.string.work_error_load, repository.ledgerRevision.value) {
        WalletList(repository.wallets())
    } }
    val state = model.tabContentOnResume(load)
    val wallets = (state.value as? WalletList)?.items
    if (wallets == null) {
        WorkFeedback(state, retry = load)
    } else {
        val allLabel = stringResource(R.string.wallet_all)
        val invalid = stringResource(R.string.wallet_invalid)
        val options = listOf(Wallet("", allLabel)) + wallets
        val labels = HashMap<String, String>(options.size)
        for (option in options) {
            labels[option.id] = when {
                option.id.isEmpty() -> allLabel
                option.archived -> stringResource(R.string.wallet_archived_name, option.name)
                option.isDefault -> stringResource(R.string.wallet_main_name, option.name)
                else -> option.name
            }
        }
        val resolved = labels[selected] ?: invalid
        LaunchedEffect(selected, resolved) { onSelect(selected, resolved) }
        WalletChoice(wallets, selected, enabled, true) { id ->
            onSelect(id, labels[id] ?: invalid)
        }
    }
}
