package id.ac.rekaptf.ui.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.rekaptf.R
import id.ac.rekaptf.ui.components.theme.RekapColor
import id.ac.rekaptf.ui.components.theme.RekapFigures
import id.ac.rekaptf.ui.components.theme.RekapShape
import id.ac.rekaptf.ui.components.theme.RekapSize
import id.ac.rekaptf.ui.components.theme.RekapSpacing
import id.ac.rekaptf.ui.components.theme.RekapTextSize

internal enum class BadgeTone { Success, Info, Muted, Danger }

internal val LocalGoHome = staticCompositionLocalOf<(() -> Unit)?> { null }

/** Baris kembali ringkas untuk layar selain tab utama. */
@Composable
internal fun ScreenBar(
    onBack: (() -> Unit)?,
    enabled: Boolean = true,
    unsavedChanges: Boolean = false,
    showHome: Boolean = true,
    action: (@Composable () -> Unit)? = null,
) {
    val home = LocalGoHome.current
    var confirmHome by rememberSaveable { mutableStateOf(false) }
    if (confirmHome && home != null) {
        AlertDialog(
            onDismissRequest = { confirmHome = false },
            title = { Text(stringResource(R.string.design_discard_title)) },
            text = { Text(stringResource(R.string.design_discard_body)) },
            confirmButton = {
                TextButton(enabled = enabled, onClick = {
                    confirmHome = false
                    home()
                }) {
                    Text(stringResource(R.string.design_discard_action), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmHome = false }) {
                    Text(stringResource(R.string.design_discard_stay))
                }
            },
        )
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = RekapSize.Touch),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack, enabled = enabled) {
                Text(stringResource(R.string.back))
            }
        }
        if (showHome && home != null) {
            val label = stringResource(R.string.home)
            IconButton(
                onClick = { if (unsavedChanges) confirmHome = true else home() },
                enabled = enabled,
                modifier = Modifier.semantics { contentDescription = label },
            ) {
                RekapGlyph(RekapIcon.Home, Modifier.size(RekapSize.IconMedium), LocalContentColor.current)
            }
        }
        Spacer(Modifier.weight(1f))
        action?.invoke()
    }
}

/** Judul bagian dengan aksi teks opsional di sisi kanan. */
@Composable
internal fun SectionHeader(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/** Panel informasi ringan: disclosure AI, status, atau catatan draf. */
@Composable
internal fun InfoPanel(
    title: String,
    body: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: String? = null,
) {
    val content: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().padding(RekapSpacing.Card),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                body?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            trailing?.let { Text(it, Modifier.clearAndSetSemantics { }) }
        }
    }
    if (onClick == null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RekapShape.TransactionCard,
            color = RekapColor.InfoSurface,
            contentColor = RekapColor.Ink,
            content = content,
        )
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().semantics { role = Role.Button },
            shape = RekapShape.TransactionCard,
            color = RekapColor.InfoSurface,
            contentColor = RekapColor.Ink,
            content = content,
        )
    }
}

/** Badge status: Terkonfirmasi, Belum masuk rekap, dan sejenisnya. */
@Composable
internal fun StatusBadge(text: String, tone: BadgeTone = BadgeTone.Info) {
    val background = when (tone) {
        BadgeTone.Success -> RekapColor.SuccessSurface
        BadgeTone.Info -> RekapColor.InfoSurface
        BadgeTone.Muted -> MaterialTheme.colorScheme.surfaceVariant
        BadgeTone.Danger -> RekapColor.DangerSurface
    }
    val foreground = when (tone) {
        BadgeTone.Success -> RekapColor.Success
        BadgeTone.Info -> RekapColor.Ink
        BadgeTone.Muted -> RekapColor.MutedText
        BadgeTone.Danger -> RekapColor.Danger
    }
    Surface(color = background, contentColor = foreground, shape = RekapShape.Badge) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = RekapSpacing.BadgeHorizontal,
                vertical = RekapSpacing.BadgeVertical,
            ),
        )
    }
}

/** Kartu dengan angka utama, dipakai Beranda dan Rekap. */
@Composable
internal fun HeroSummary(
    caption: String,
    amount: String,
    supporting: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    footnote: String? = null,
    meta: String? = null,
    amountColor: Color = RekapColor.OnPop,
    shape: Shape = RekapShape.Hero,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = RekapColor.Accent,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Column(
            Modifier.padding(RekapSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
        ) {
            FlowRow(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    caption,
                    modifier = Modifier.padding(vertical = RekapSpacing.Micro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                )
                meta?.let {
                    Surface(
                        shape = RekapShape.Badge,
                        color = RekapColor.OnPop.copy(alpha = 0.08f),
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    ) {
                        Text(
                            it,
                            modifier = Modifier.padding(
                                horizontal = RekapSpacing.Tight,
                                vertical = RekapSpacing.Micro,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
            Text(
                amount,
                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = RekapFigures.Tabular),
                color = amountColor,
            )
            Text(supporting, style = MaterialTheme.typography.bodyMedium)
            if (actionLabel != null && onAction != null) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
                ) {
                    if (footnote != null) {
                        Text(
                            footnote,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    Surface(
                        onClick = onAction,
                        shape = RekapShape.Badge,
                        color = RekapColor.Ink,
                        contentColor = RekapColor.OnPop,
                    ) {
                        Row(
                            Modifier.heightIn(min = RekapSize.Touch).padding(horizontal = RekapSpacing.Card),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            } else {
                footnote?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                    )
                }
            }
        }
    }
}

/** Kartu komposisi kategori pada Beranda dan Rekap. */
@Composable
internal fun CompositionTile(label: String, amount: String, sharePercent: Int, modifier: Modifier = Modifier, color: Color = RekapColor.Sky) {
    Surface(
        modifier = modifier,
        shape = RekapShape.TransactionCard,
        color = color,
        contentColor = RekapColor.OnPop,
    ) {
        Column(
            Modifier.padding(RekapSpacing.Card),
            verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = RekapColor.OnPop)
            Amount(amount, style = MaterialTheme.typography.titleMedium, color = RekapColor.OnPop)
            Text("$sharePercent%", style = MaterialTheme.typography.labelSmall, color = RekapColor.OnPop)
        }
    }
}

/** Keadaan kosong dengan tindakan lanjutan opsional. */
@Composable
internal fun EmptyState(title: String, body: String? = null, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().background(RekapColor.Surface, RekapShape.BentoLarge).padding(RekapSpacing.Section),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        body?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (actionLabel != null && onAction != null) {
            PrimaryAction(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/** Pemilih segmen periode atau filter. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun <T> ChipSelector(
    options: List<T>,
    selected: T,
    enabled: Boolean = true,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Small),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
    ) {
        options.forEach { option ->
            val active = option == selected
            val corner = animateIntAsState(
                targetValue = if (active) 32 else 50,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "filterCornerPercent",
            )
            FilterChip(
                modifier = Modifier.heightIn(min = RekapSize.Touch),
                selected = active,
                enabled = enabled,
                onClick = { onSelect(option) },
                label = { Text(label(option), style = MaterialTheme.typography.labelLarge) },
                shape = RoundedCornerShape(percent = corner.value.coerceIn(0, 50)),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = RekapColor.Ink,
                    selectedContainerColor = RekapColor.Accent,
                    selectedLabelColor = RekapColor.Background,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = enabled,
                    selected = active,
                    borderColor = RekapColor.Hairline,
                    selectedBorderColor = RekapColor.Accent,
                ),
            )
        }
    }
}

/** Baris metadata pada layar detail. */
@Composable
internal fun MetaRow(label: String, value: String) {
    if (value.isBlank()) return
    Column(
        Modifier.fillMaxWidth().padding(vertical = RekapSpacing.Meta),
        verticalArrangement = Arrangement.spacedBy(RekapSpacing.Micro),
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

/** Satu tahap pemrosesan bukti dengan penanda aktif/selesai. */
@Composable
internal fun StepRow(index: Int, title: String, active: Boolean, done: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = RekapSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        Surface(
            modifier = Modifier.size(RekapSize.IconLarge),
            shape = RekapShape.Square,
            color = when {
                done -> RekapColor.Ink
                active -> RekapColor.Accent
                else -> Color.Transparent
            },
            border = BorderStroke(RekapSize.StrokeHairline, RekapColor.Ink.copy(alpha = if (active || done) 1f else 0.35f)),
            contentColor = if (done || active) RekapColor.OnPop else RekapColor.Ink,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(
                    if (done) "✓" else index.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterVertically).clearAndSetSemantics { },
                )
            }
        }
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = if (active || done) RekapColor.Ink else RekapColor.MutedText,
        )
    }
}

/** Panah navigasi dekoratif; makna tindakan dibawa label tombol. */
@Composable
internal fun ForwardGlyph() {
    RekapGlyph(RekapIcon.ChevronRight, Modifier.size(RekapSize.IconSmall), androidx.compose.material3.LocalContentColor.current)
}

/** Garis pemisah tipis 1 dp sesuai token Outline. */
@Composable
internal fun HairLine(modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().heightIn(min = 1.dp).background(RekapColor.Outline))
}

/** Garis buku besar: lebih redup dari Outline agar isi tetap menonjol. */
@Composable
internal fun LedgerRule(modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().heightIn(min = 1.dp).background(RekapColor.Hairline))
}

/** Nominal rupiah rata kanan dengan angka tabular agar kolom nominal sejajar. */
@Composable
internal fun Amount(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleSmall.copy(
        fontSize = RekapTextSize.Amount,
        fontWeight = FontWeight.Bold,
    ),
    color: Color = RekapColor.Ink,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(fontFeatureSettings = RekapFigures.Tabular),
        color = color,
        textAlign = TextAlign.End,
    )
}

/**
 * Satu baris buku besar: keterangan dua baris di kiri, nominal dan status di
 * kanan. Dipakai daftar transaksi, draf, dan rekap tanpa kartu berbingkai.
 */
@Composable
internal fun LedgerRow(
    title: String,
    amount: String,
    meta: String? = null,
    status: String? = null,
    statusColor: Color = RekapColor.Success,
    onClick: (() -> Unit)? = null,
) {
    val content: @Composable ColumnScope.() -> Unit = {
        Row(
            Modifier.fillMaxWidth().heightIn(min = RekapSize.Touch)
                .background(RekapColor.Surface, RekapShape.Panel).padding(RekapSpacing.Card),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RekapSpacing.TextGap)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = RekapColor.Ink)
                meta?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = RekapColor.MutedText,
                        maxLines = 2,
                    )
                }
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(RekapSpacing.TextGap)) {
                Amount(amount)
                status?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = statusColor)
                }
            }
        }
        Spacer(Modifier.heightIn(min = RekapSpacing.Micro))
    }
    if (onClick == null) {
        Column(Modifier.fillMaxWidth(), content = content)
    } else {
        Column(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick),
            content = content,
        )
    }
}

/** Aksi data usaha dan laporan. */
@Composable
internal fun ActionRow(
    label: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    accent: Color? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier.fillMaxWidth().padding(vertical = RekapSpacing.TextGap)
            .clip(RekapShape.Panel).background(accent ?: RekapColor.Surface)
            .heightIn(min = RekapSize.Touch)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(RekapSpacing.Card),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RekapSpacing.Tight),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RekapSpacing.TextGap)) {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = if (accent != null) RekapColor.OnPop else if (enabled) RekapColor.Ink else RekapColor.MutedText,
            )
            detail?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = RekapColor.MutedText)
            }
        }
        RekapGlyph(RekapIcon.ChevronRight, Modifier.size(RekapSize.IconSmall), if (accent == null) RekapColor.Ink else RekapColor.OnPop)
    }
}
