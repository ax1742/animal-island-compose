package io.github.animalisland.compose.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.MotionDurationScale
import io.github.animalisland.compose.tokens.animation.IslandAnimationTokens
import io.github.animalisland.compose.tokens.animation.IslandEasing
import io.github.animalisland.compose.tokens.animation.IslandSpring
import io.github.animalisland.compose.tokens.animation.IslandTiming
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import kotlin.math.roundToInt

@Immutable
data class IslandMotionSettings(
    val enabled: Boolean = true,
    val previewDurationMultiplier: Float = 1f,
) {
    init {
        require(previewDurationMultiplier.isFinite() && previewDurationMultiplier > 0f)
    }

    internal fun scale(milliseconds: Int): Int =
        (milliseconds.toDouble() * previewDurationMultiplier).roundToInt()
}

val LocalIslandMotionSettings = staticCompositionLocalOf { IslandMotionSettings() }

enum class IslandTransition {
    Instant, Press, Focus, Toggle, Expand, ModalMask, ModalPanel, DrawerMask, DrawerPanel,
    Dropdown, PickerPanel, Tooltip, Notification, Page, Progress, SelectionStroke, SelectionSplash,
    PreviewMask, PreviewPanel, ListChange, CardHover, ChartReveal, UploadHover, LoadingReveal,
    LoadingEnter, LoadingExit, ScrollToTop, CountValue, DigitRoll, Badge, Cursor, Calendar,
    ClockEnter, PassThroughHover, Tag, Scrollbar, CountPop, CountRing, CountSparkle, CountBadge, BackTopControl,
}

fun <T> IslandTiming.spec(settings: IslandMotionSettings = IslandMotionSettings()): FiniteAnimationSpec<T> {
    if (!settings.enabled) return snap()
    return tween(settings.scale(durationMs), settings.scale(delayMs), easing)
}

fun <T> IslandSpring.spec(settings: IslandMotionSettings = IslandMotionSettings()): FiniteAnimationSpec<T> {
    if (!settings.enabled) return snap()
    return spring(dampingRatio = dampingRatio, stiffness = stiffness)
}

@Composable
fun <T> islandAnimationSpec(
    transition: IslandTransition,
    override: IslandTiming? = null,
): FiniteAnimationSpec<T> = (override ?: transition.timing(islandTokens.animation)).spec(LocalIslandMotionSettings.current)

@Immutable
data class IslandMotionFrame(val fraction: Float, val value: Float)

fun IslandTiming.frameSpec(
    frames: List<IslandMotionFrame>,
    settings: IslandMotionSettings = IslandMotionSettings(),
): FiniteAnimationSpec<Float> {
    if (!settings.enabled || durationMs == 0) return spec(settings)
    val duration = settings.scale(durationMs)
    if (duration == 0) return snap(settings.scale(delayMs))
    return keyframes {
        durationMillis = duration
        delayMillis = settings.scale(delayMs)
        frames.forEach { frame ->
            frame.value at (duration * frame.fraction).roundToInt() using easing
        }
    }
}

enum class IslandCycleShape { Continuous, Blink }

@Immutable
data class IslandCycle(
    val timing: IslandTiming,
    val repeatMode: RepeatMode = RepeatMode.Restart,
    val reverseValues: Boolean = false,
    val staticPhase: Float = 0f,
    val shape: IslandCycleShape = IslandCycleShape.Continuous,
)

@Composable
fun rememberIslandCyclePhase(
    cycle: IslandCycle,
    running: Boolean,
    phaseOffsetMs: Int = 0,
    label: String = "Island cycle",
): State<Float> {
    val settings = LocalIslandMotionSettings.current
    // Compose applies the duration setting itself. Use it here only to pause decoration.
    val systemScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    if (!running || !settings.enabled || systemScale == 0f || cycle.timing.durationMs == 0) {
        return rememberUpdatedState(cycle.staticPhase)
    }
    val offset = settings.scale(phaseOffsetMs)
    val initialOffset = if (offset < 0) {
        StartOffset((-offset.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), StartOffsetType.FastForward)
    } else {
        StartOffset(offset)
    }
    val motion = rememberInfiniteTransition(label = label)
    val duration = settings.scale(cycle.timing.durationMs).coerceAtLeast(1)
    val loop = if (cycle.shape == IslandCycleShape.Blink) {
        keyframes<Float> {
            durationMillis = duration.coerceAtLeast(2)
            1f at 0 using IslandEasing.StepEnd
            0f at durationMillis / 2 using IslandEasing.StepEnd
            1f at durationMillis
        }
    } else {
        tween(
            durationMillis = duration,
            delayMillis = settings.scale(cycle.timing.delayMs),
            easing = cycle.timing.easing,
        )
    }
    return motion.animateFloat(
        initialValue = if (cycle.reverseValues) 1f else 0f,
        targetValue = if (cycle.reverseValues) 0f else 1f,
        animationSpec = infiniteRepeatable(
            animation = loop,
            repeatMode = cycle.repeatMode,
            initialStartOffset = initialOffset,
        ),
        label = label,
    )
}

@Immutable
data class IslandCountdownShake(
    val timing: IslandTiming,
    val distanceDp: Float,
    val rotationDegrees: Float,
)

fun countdownShake(
    urgent: Boolean,
    tokens: IslandAnimationTokens = IslandAnimationTokens(),
): IslandCountdownShake = if (urgent) {
    IslandCountdownShake(IslandTiming(IslandTimings.CountdownUrgentShakeMs, tokens.easing), distanceDp = 2.5f, rotationDegrees = 0.9f)
} else {
    IslandCountdownShake(IslandTiming(IslandTimings.CountdownShakeMs, tokens.easing), distanceDp = 1.5f, rotationDegrees = 0.6f)
}
