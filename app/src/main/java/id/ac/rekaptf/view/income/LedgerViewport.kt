package id.ac.rekaptf.view.income

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import id.ac.rekaptf.R

// Keep the lazy list bounded when the header occupies most of a short window.
@Composable
internal fun Modifier.ledgerViewport(available: androidx.compose.ui.unit.Dp): Modifier {
    val minimum = dimensionResource(R.dimen.ledger_min_height) * LocalDensity.current.fontScale.coerceAtLeast(1f)
    return if (available < minimum) verticalScroll(rememberScrollState()).height(minimum) else this
}
