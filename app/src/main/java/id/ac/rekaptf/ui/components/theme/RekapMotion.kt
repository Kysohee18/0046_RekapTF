package id.ac.rekaptf.ui.components.theme

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

internal object RekapMotion {
    private const val PageMillis = 150
    private const val ExitMillis = 45
    private const val TouchMillis = 80
    val slideDistance = 10.dp
    val fadeOut = tween<Float>(ExitMillis, easing = FastOutLinearInEasing)
    val fadeIn = tween<Float>(PageMillis - ExitMillis, ExitMillis, LinearOutSlowInEasing)
    val slide = tween<IntOffset>(PageMillis - ExitMillis, ExitMillis, LinearOutSlowInEasing)

    // Offset represents the tab pair and the slot within it. Springs retain velocity on retarget.
    val indicator = spring<Offset>(dampingRatio = 0.88f, stiffness = 430f, visibilityThreshold = Offset(0.005f, 0.005f))
    val tail = spring<Offset>(dampingRatio = 0.95f, stiffness = 320f, visibilityThreshold = Offset(0.005f, 0.005f))
    val press = tween<Float>(TouchMillis, easing = LinearOutSlowInEasing)
    val release = spring<Float>(dampingRatio = 0.85f, stiffness = 650f)
    const val PressScale = 0.94f
}
