package id.ac.rekaptf.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import id.ac.rekaptf.R
import id.ac.rekaptf.data.displayDate
import id.ac.rekaptf.data.parseDate
import id.ac.rekaptf.ui.components.theme.RekapShape
import id.ac.rekaptf.ui.components.theme.RekapSpacing
import java.time.LocalDate

private const val MillisPerDay = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickerField(
    label: String,
    value: String,
    enabled: Boolean,
    allowClear: Boolean = false,
    onChange: (String) -> Unit,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    SecondaryAction(
        onClick = { visible = true },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                if (value.isBlank()) stringResource(R.string.work_pick_date) else displayDate(value),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        ForwardGlyph()
    }
    if (visible) {
        val initialDate = parseDate(value)
        // Material3 represents a calendar day as the start of that day in UTC.
        val picker = rememberDatePickerState(
            initialSelectedDateMillis = initialDate?.toEpochDay()?.times(MillisPerDay),
            yearRange = minOf(1900, initialDate?.year ?: 1900)..maxOf(2100, initialDate?.year ?: 2100),
        )
        val actionColors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
        val close = { visible = false }
        DatePickerDialog(
            onDismissRequest = close,
            shape = RekapShape.Panel,
            confirmButton = {
                TextButton(
                    onClick = {
                        picker.selectedDateMillis?.let {
                            onChange(LocalDate.ofEpochDay(Math.floorDiv(it, MillisPerDay)).toString())
                        }
                        close()
                    },
                    enabled = enabled && picker.selectedDateMillis != null,
                    colors = actionColors,
                ) { Text(stringResource(R.string.work_pick_date)) }
            },
            dismissButton = {
                TextButton(onClick = close, colors = actionColors) {
                    Text(stringResource(R.string.cancel))
                }
            },
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                DatePicker(
                    state = picker,
                    colors = DatePickerDefaults.colors(
                        todayContentColor = MaterialTheme.colorScheme.onSurface,
                        todayDateBorderColor = MaterialTheme.colorScheme.secondary,
                    ),
                    title = {
                        Text(
                            label,
                            modifier = Modifier.padding(
                                start = RekapSpacing.Page,
                                top = RekapSpacing.Card,
                                bottom = RekapSpacing.Small,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    showModeToggle = false,
                )
                if (allowClear && value.isNotBlank()) {
                    TextButton(
                        onClick = {
                            onChange("")
                            close()
                        },
                        enabled = enabled,
                        modifier = Modifier.padding(horizontal = RekapSpacing.Card),
                        colors = actionColors,
                    ) { Text(stringResource(R.string.work_clear_date)) }
                }
            }
        }
    }
}
