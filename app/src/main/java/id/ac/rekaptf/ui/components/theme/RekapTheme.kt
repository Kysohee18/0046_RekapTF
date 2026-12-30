package id.ac.rekaptf.ui.components.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import id.ac.rekaptf.R

/** Dark Bento Pop. Ink untuk permukaan gelap, OnPop untuk permukaan terang. */
internal object RekapColor {
    val OnPop: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.on_pop)
    val PopMuted: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.on_pop_muted)
    val Sky: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.accent_sky)
    val Pink: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_review)
    val Delete: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.danger_action)
    val DangerBorder: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.danger_border)

    val Background: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_page)
    val Ink: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.brand_primary)
    val Accent: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.brand_accent)
    val InfoSurface: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_info)
    val Surface: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_card)
    val Panel: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_panel)
    val MutedText: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.text_secondary)
    val Outline: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.outline_default)

    val Hairline: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.outline_hairline)
    val Danger: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_danger)
    val DangerSurface: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_danger_container)
    val SuccessSurface: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_success_container)
    val Success: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_success)
    val SurfaceLow: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_low)
    val SurfaceVariant: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_variant)
    val SurfaceHighest: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_highest)
    val OnErrorContainer: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_danger)
}

internal object RekapShape {
    val BentoLarge: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_bento_large))
    val Square: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_square))
    val Small: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_small))
    val Panel: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_panel))
    val TransactionCard: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
    val DraftCard: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
    val Badge: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
    val Hero: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_hero))
    val SheetTop: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(
            topStart = dimensionResource(R.dimen.radius_sheet),
            topEnd = dimensionResource(R.dimen.radius_sheet),
        )
    val Sheet: RoundedCornerShape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(dimensionResource(R.dimen.radius_sheet))
}

internal object RekapSpacing {
    val Page: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_page)
    val PageVertical: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_page_vertical)
    val Section: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_section)
    val Auth: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_auth)
    val Card: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_card)
    val Tight: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_tight)
    val Small: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_small)
    val Micro: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_micro)
    val TextGap: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_text_gap)
    val Meta: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_meta)
    val FieldGap: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_field_gap)
    val BadgeHorizontal: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_badge_horizontal)
    val BadgeVertical: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_badge_vertical)
    val ActionHorizontal: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_action_horizontal)
    val ActionVertical: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_action_vertical)
    val SheetHorizontal: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_sheet_horizontal)
    val SheetVertical: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.spacing_sheet_vertical)
}

internal object RekapSize {
    val SignInWidth: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_sign_in_width)
    val LoadingContainer: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_loading_container)
    val Touch: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_touch_target)
    val CompactTouch: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_compact_touch)
    val Action: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_action_min)
    val Input: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_input_min)
    val TransactionRow: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_transaction_row)
    val DraftRow: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_draft_row)
    val ContentWidth: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_content_width)
    val MaxContentWidth: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_content_max_width)
    val PreviewMaxHeight: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_preview_max_height)
    val EmptyTextMaxWidth: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_empty_text_max_width)
    val DraftRowTall: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_draft_row_tall)
    val Indicator: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_indicator)
    val ProgressStroke: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_progress_stroke)
    val StrokeHairline: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.stroke_hairline)
    val StrokeGlyphRegular: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.stroke_glyph_regular)
    val StrokeGlyphThin: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.stroke_glyph_thin)
    val ThumbWidth: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_thumb_width)
    val ThumbHeight: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_thumb_height)
    val IconMicro: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_micro)
    val IconCompact: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_compact)
    val IconSmall: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_small)
    val IconMedium: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_medium)
    val IconLarge: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_large)
    val IconHero: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_hero)
    val IconBadge: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_badge)
    val IconEmpty: Dp
        @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_size_empty)
}

/** Ukuran huruf/line height dari `dimens.xml`, dikonversi ke sp agar font scale tetap dihormati. */
internal object RekapTextSize {
    val Display: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_display)
    val DisplayLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_display)
    val Title: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_title)
    val TitleLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_title)
    val Section: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_section)
    val SectionLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_section)
    val Body: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_body)
    val BodyLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_body)
    val BodyCompact: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_body_compact)
    val BodyCompactLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_body_compact)
    val Label: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_label)
    val LabelLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_label)
    val Caption: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_caption)
    val CaptionLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_caption)
    val Micro: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_micro)
    val MicroLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_micro)
    val CaptionCompact: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_caption_compact)
    val CaptionCompactLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_caption_compact)
    val Amount: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_amount)
    val AmountLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_amount)
    val EmptyTitle: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_empty_title)
    val EmptyTitleLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_empty_title)
    val Counter: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.text_size_counter)
    val CounterLine: TextUnit
        @Composable @ReadOnlyComposable get() = textSize(R.dimen.line_height_counter)
}

private val robotoFlex = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(
            R.font.roboto_flex,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    },
)

internal object RekapFigures {
    const val Tabular: String = "tnum"
}

@Composable
private fun rekapColorScheme() = darkColorScheme(
    primary = RekapColor.Accent,
    onPrimary = RekapColor.OnPop,
    primaryContainer = RekapColor.InfoSurface,
    onPrimaryContainer = RekapColor.Ink,
    secondary = RekapColor.Sky,
    onSecondary = RekapColor.OnPop,
    secondaryContainer = RekapColor.InfoSurface,
    onSecondaryContainer = RekapColor.Ink,
    tertiary = RekapColor.Pink,
    onTertiary = RekapColor.OnPop,
    tertiaryContainer = RekapColor.InfoSurface,
    onTertiaryContainer = RekapColor.Ink,
    surface = RekapColor.Background,
    onSurface = RekapColor.Ink,
    surfaceVariant = RekapColor.SurfaceVariant,
    onSurfaceVariant = RekapColor.MutedText,
    background = RekapColor.Background,
    onBackground = RekapColor.Ink,
    surfaceContainerLowest = RekapColor.Background,
    surfaceContainerLow = RekapColor.SurfaceLow,
    surfaceContainer = RekapColor.Panel,
    surfaceContainerHigh = RekapColor.SurfaceVariant,
    surfaceContainerHighest = RekapColor.SurfaceHighest,
    outline = RekapColor.Outline,
    outlineVariant = RekapColor.Hairline,
    inverseSurface = RekapColor.Ink,
    inverseOnSurface = RekapColor.OnPop,
    error = RekapColor.Danger,
    onError = RekapColor.OnPop,
    errorContainer = RekapColor.DangerSurface,
    onErrorContainer = RekapColor.OnErrorContainer,
)

@Composable
private fun rekapShapes() = Shapes(
    extraSmall = RekapShape.Square,
    small = RekapShape.Small,
    medium = RekapShape.Panel,
    large = RekapShape.TransactionCard,
    extraLarge = RekapShape.Sheet,
)

@Composable
private fun rekapTypography(): Typography {
    val display = type(FontWeight.Bold, RekapTextSize.Display, RekapTextSize.DisplayLine)
    val cardTitle = type(FontWeight.Bold, RekapTextSize.Title, RekapTextSize.TitleLine)
    val section = type(FontWeight.SemiBold, RekapTextSize.Section, RekapTextSize.SectionLine)
    val body = type(FontWeight.Normal, RekapTextSize.Body, RekapTextSize.BodyLine)
    val label = type(FontWeight.SemiBold, RekapTextSize.Label, RekapTextSize.LabelLine)
    val caption = type(FontWeight.Normal, RekapTextSize.Caption, RekapTextSize.CaptionLine)
    val micro = type(FontWeight.SemiBold, RekapTextSize.Micro, RekapTextSize.MicroLine)
    return Typography(
        displayLarge = display,
        displaySmall = display,
        headlineMedium = type(FontWeight.Bold, RekapTextSize.Counter, RekapTextSize.CounterLine),
        headlineSmall = cardTitle.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = type(FontWeight.SemiBold, RekapTextSize.EmptyTitle, RekapTextSize.EmptyTitleLine),
        titleMedium = section,
        titleSmall = label,
        bodyLarge = section.copy(fontWeight = FontWeight.Normal),
        bodyMedium = body,
        bodySmall = caption,
        labelLarge = label,
        labelMedium = type(FontWeight.SemiBold, RekapTextSize.CaptionCompact, RekapTextSize.CaptionCompactLine),
        labelSmall = micro,
    )
}

@Composable
@ReadOnlyComposable
private fun textSize(id: Int): TextUnit = with(LocalDensity.current) {
    dimensionResource(id).toSp()
}

private fun type(weight: FontWeight, size: TextUnit, lineHeight: TextUnit): TextStyle = TextStyle(
    fontFamily = robotoFlex,
    fontFeatureSettings = RekapFigures.Tabular,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun RekapTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = rekapColorScheme(),
        shapes = rekapShapes(),
        typography = rekapTypography(),
        content = content,
    )
}
