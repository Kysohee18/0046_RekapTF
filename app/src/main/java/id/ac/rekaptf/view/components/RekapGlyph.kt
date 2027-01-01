package id.ac.rekaptf.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

internal enum class RekapIcon {
    Receipt,
    Payment,
    Account,
    Search,
    Close,
    Back,
    Calendar,
    CaretDown,
    ChevronRight,
    Check,
    SearchOff,
    FilterOff,
    CloudOff,
    Refresh,
    Info,
    Hourglass,
    Alert,
    Clock,
    Document,
    Home,
    Transfers,
    Chart,
}

@Composable
internal fun RekapGlyph(icon: RekapIcon, modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier) {
        val unit = size.minDimension / 24f
        val stroke = 2f * unit
        val style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                tint,
                Offset(x1 * unit, y1 * unit),
                Offset(x2 * unit, y2 * unit),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
        when (icon) {
            RekapIcon.Receipt -> {
                val body = Path().apply {
                    moveTo(6f * unit, 3f * unit)
                    lineTo(18f * unit, 3f * unit)
                    lineTo(18f * unit, 19f * unit)
                    lineTo(16f * unit, 17f * unit)
                    lineTo(14f * unit, 19f * unit)
                    lineTo(12f * unit, 17f * unit)
                    lineTo(10f * unit, 19f * unit)
                    lineTo(8f * unit, 17f * unit)
                    lineTo(6f * unit, 19f * unit)
                    close()
                }
                drawPath(body, tint, style = style)
                line(9f, 8f, 15f, 8f)
                line(9f, 12f, 15f, 12f)
            }
            RekapIcon.Payment -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(3f * unit, 6f * unit),
                    size = Size(18f * unit, 12f * unit),
                    cornerRadius = CornerRadius(2f * unit, 2f * unit),
                    style = style,
                )
                drawCircle(tint, radius = 2.4f * unit, center = Offset(12f * unit, 12f * unit), style = style)
                line(6f, 9f, 8f, 9f)
            }
            RekapIcon.Account -> {
                drawCircle(tint, radius = 3.6f * unit, center = Offset(12f * unit, 8.5f * unit), style = style)
                val shoulders = Path().apply {
                    moveTo(5f * unit, 20f * unit)
                    cubicTo(5f * unit, 15.5f * unit, 8f * unit, 14f * unit, 12f * unit, 14f * unit)
                    cubicTo(16f * unit, 14f * unit, 19f * unit, 15.5f * unit, 19f * unit, 20f * unit)
                }
                drawPath(shoulders, tint, style = style)
            }
            RekapIcon.Search -> {
                drawCircle(tint, radius = 5.5f * unit, center = Offset(10.5f * unit, 10.5f * unit), style = style)
                line(14.5f, 14.5f, 19f, 19f)
            }
            RekapIcon.Close -> {
                line(6f, 6f, 18f, 18f)
                line(18f, 6f, 6f, 18f)
            }
            RekapIcon.Back -> {
                line(19f, 12f, 5f, 12f)
                line(5f, 12f, 11f, 6f)
                line(5f, 12f, 11f, 18f)
            }
            RekapIcon.Calendar -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(4f * unit, 5f * unit),
                    size = Size(16f * unit, 15f * unit),
                    cornerRadius = CornerRadius(2f * unit, 2f * unit),
                    style = style,
                )
                line(4f, 9f, 20f, 9f)
                line(8f, 3f, 8f, 6f)
                line(16f, 3f, 16f, 6f)
            }
            RekapIcon.CaretDown -> {
                line(7f, 10f, 12f, 15f)
                line(12f, 15f, 17f, 10f)
            }
            RekapIcon.ChevronRight -> {
                line(9f, 5f, 16f, 12f)
                line(16f, 12f, 9f, 19f)
            }
            RekapIcon.Check -> {
                line(4f, 12f, 9f, 17f)
                line(9f, 17f, 20f, 6f)
            }
            RekapIcon.SearchOff -> {
                drawCircle(tint, radius = 5.5f * unit, center = Offset(10f * unit, 10f * unit), style = style)
                line(14f, 14f, 18f, 18f)
                line(4f, 4f, 20f, 20f)
            }
            RekapIcon.FilterOff -> {
                line(4f, 5f, 20f, 5f)
                line(20f, 5f, 14f, 12f)
                line(14f, 12f, 14f, 19f)
                line(10f, 17f, 10f, 12f)
                line(10f, 12f, 4f, 5f)
                line(4f, 20f, 20f, 4f)
            }
            RekapIcon.CloudOff -> {
                val cloud = Path().apply {
                    moveTo(7f * unit, 18f * unit)
                    cubicTo(3.5f * unit, 18f * unit, 3f * unit, 12.5f * unit, 7f * unit, 12f * unit)
                    cubicTo(7f * unit, 8f * unit, 12f * unit, 6.5f * unit, 14.5f * unit, 9.5f * unit)
                    cubicTo(17.5f * unit, 8.5f * unit, 20.5f * unit, 11f * unit, 19.5f * unit, 14f * unit)
                    cubicTo(21.5f * unit, 15f * unit, 20.5f * unit, 18f * unit, 17f * unit, 18f * unit)
                    close()
                }
                drawPath(cloud, tint, style = style)
                line(4f, 4f, 20f, 20f)
            }
            RekapIcon.Refresh -> {
                drawArc(
                    color = tint,
                    startAngle = 35f,
                    sweepAngle = 285f,
                    useCenter = false,
                    topLeft = Offset(4f * unit, 4f * unit),
                    size = Size(16f * unit, 16f * unit),
                    style = style,
                )
                line(17f, 3f, 20f, 7f)
                line(20f, 7f, 16f, 8f)
            }
            RekapIcon.Info -> {
                drawCircle(tint, radius = 8f * unit, center = Offset(12f * unit, 12f * unit), style = style)
                line(12f, 11f, 12f, 17f)
                drawCircle(tint, radius = 1.1f * unit, center = Offset(12f * unit, 8f * unit))
            }
            RekapIcon.Hourglass -> {
                line(7f, 4f, 17f, 4f)
                line(7f, 20f, 17f, 20f)
                line(8f, 4f, 12f, 11f)
                line(8f, 20f, 12f, 11f)
                line(16f, 4f, 12f, 11f)
                line(16f, 20f, 12f, 11f)
            }
            RekapIcon.Alert -> {
                drawCircle(tint, radius = 8f * unit, center = Offset(12f * unit, 12f * unit), style = style)
                line(12f, 7f, 12f, 13f)
                drawCircle(tint, radius = 1.1f * unit, center = Offset(12f * unit, 17f * unit))
            }
            RekapIcon.Clock -> {
                drawCircle(tint, radius = 8f * unit, center = Offset(12f * unit, 12f * unit), style = style)
                line(12f, 7f, 12f, 12f)
                line(12f, 12f, 16f, 14f)
            }
            RekapIcon.Document -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(5f * unit, 3f * unit),
                    size = Size(14f * unit, 18f * unit),
                    cornerRadius = CornerRadius(2f * unit, 2f * unit),
                    style = style,
                )
                line(8f, 9f, 16f, 9f)
                line(8f, 13f, 16f, 13f)
                line(8f, 17f, 13f, 17f)
            }
            RekapIcon.Home -> {
                line(3f, 11f, 12f, 3f)
                line(12f, 3f, 21f, 11f)
                line(5f, 10f, 5f, 20f)
                line(5f, 20f, 19f, 20f)
                line(19f, 20f, 19f, 10f)
                line(12f, 15f, 12f, 20f)
            }
            RekapIcon.Transfers -> {
                line(4f, 8f, 20f, 8f)
                line(16f, 4f, 20f, 8f)
                line(16f, 12f, 20f, 8f)
                line(20f, 16f, 4f, 16f)
                line(8f, 12f, 4f, 16f)
                line(8f, 20f, 4f, 16f)
            }
            RekapIcon.Chart -> {
                line(4f, 20f, 20f, 20f)
                line(6f, 16f, 6f, 12f)
                line(12f, 16f, 12f, 8f)
                line(18f, 16f, 18f, 4f)
            }
        }
    }
}
