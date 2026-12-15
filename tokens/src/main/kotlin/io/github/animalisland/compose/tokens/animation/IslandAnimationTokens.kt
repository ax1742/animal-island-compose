package io.github.animalisland.compose.tokens.animation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.runtime.Immutable

object IslandEasing {
    val Standard: Easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    val CssEase: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    val CssEaseOut: Easing = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val CssEaseInOut: Easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
    val Drawer: Easing = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)
    val StepEnd: Easing = Easing { fraction -> if (fraction < 1f) 0f else 1f }
    val Linear: Easing = LinearEasing

    val BackTop: Easing = Easing { fraction ->
        if (fraction < 0.5f) 2f * fraction * fraction else 1f - (2f - 2f * fraction) * (2f - 2f * fraction) / 2f
    }
    val CountUpDefault: Easing = Easing { fraction ->
        val rest = 1f - fraction
        1f - rest * rest * rest
    }
}

@Immutable
data class IslandAnimationTokens(
    val fastMs: Int = 150,
    val baseMs: Int = 250,
    val slowMs: Int = 350,
    val easing: Easing = IslandEasing.Standard,
) {
    init {
        require(fastMs >= 0 && baseMs >= 0 && slowMs >= 0)
    }
}

@Immutable
data class IslandTiming(
    val durationMs: Int,
    val easing: Easing = IslandEasing.Standard,
    val delayMs: Int = 0,
) {
    init {
        require(durationMs >= 0 && delayMs >= 0)
    }
}

@Immutable
data class IslandSpring(
    val dampingRatio: Float,
    val stiffness: Float,
) {
    init {
        require(dampingRatio.isFinite() && dampingRatio >= 0f)
        require(stiffness.isFinite() && stiffness > 0f)
    }
}

// Fixed source timings, including Less-time values and local overrides.
object IslandTimings {
    val Instant = IslandTiming(0)
    val DefaultCssFast = IslandTiming(150, IslandEasing.CssEase)
    val FixedStandardFast = IslandTiming(150)
    val FixedStandardBase = IslandTiming(250)
    val FixedStandardSlow = IslandTiming(350)
    val CssShort = IslandTiming(200, IslandEasing.CssEase)
    val CssBase = IslandTiming(250, IslandEasing.CssEase)
    val CssMedium = IslandTiming(300, IslandEasing.CssEase)
    val Focus = IslandTiming(200)
    val ExpandHeight = IslandTiming(300)
    val DrawerMask = IslandTiming(360, IslandEasing.CssEase)
    val DrawerPanel = IslandTiming(360, IslandEasing.Drawer)
    val PickerPanel = IslandTiming(200)
    val ProgressFill = IslandTiming(600)
    val CheckStroke = IslandTiming(300, IslandEasing.CssEase, delayMs = 200)
    val SelectionSplash = IslandTiming(600, IslandEasing.CssEase)
    val CursorSlide = IslandTiming(500, IslandEasing.CssEaseOut)
    val CountUp = IslandTiming(2_000, IslandEasing.CountUpDefault)
    val CountUpPop = IslandTiming(700)
    val CountUpRing = IslandTiming(700, delayMs = 120)
    val CountUpSparkle = IslandTiming(720)
    val CountUpBadge = IslandTiming(500)
    val BackTopScroll = IslandTiming(300, IslandEasing.BackTop)
    val BackTopControl = IslandTiming(300)
    val LoadingReveal = IslandTiming(600, IslandEasing.Linear)

    val ButtonSpin = IslandTiming(2_500, IslandEasing.Linear)
    val SwitchSpin = IslandTiming(600, IslandEasing.Linear)
    val UploadSpin = IslandTiming(800, IslandEasing.Linear)
    val TableSpin = IslandTiming(1_000, IslandEasing.Linear)
    val TableDash = IslandTiming(1_500, IslandEasing.CssEaseInOut)
    val Shimmer = IslandTiming(1_600, IslandEasing.CssEaseInOut)
    val WaveFront = IslandTiming(6_000, IslandEasing.Linear)
    val WaveBack = IslandTiming(9_000, IslandEasing.Linear)
    val SailboatBob = IslandTiming(1_000, IslandEasing.CssEaseInOut)
    val SailboatWave = IslandTiming(4_000, IslandEasing.Linear)
    val LeafWiggle = IslandTiming(2_000, IslandEasing.CssEaseInOut)
    val ClockBlink = IslandTiming(1_000, IslandEasing.StepEnd)
    // The pinned upstream has no spring. This is available only for Android-specific contracts.
    val AndroidSpring = IslandSpring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)

    const val CountdownShakeMs = 1_000
    const val CountdownUrgentShakeMs = 650
    const val SnowFallMinMs = 6_000
    const val SnowFallMaxMs = 12_000
    const val WavePeriodDp = 128f
    const val PickerOffsetDp = -6f
    const val CarouselOffsetDp = 18f
    const val NotificationOffsetDp = 16f
    const val DrawerBackgroundScale = 0.94f
    const val DrawerBackgroundRadiusDp = 14f
    const val ModalStartScale = 0.92f
    const val RateBurstStepMs = 60
    const val TypewriterStepMs = 90
    const val ModalTypewriterStepMs = 80
}

object IslandBehaviorTiming {
    const val TooltipHoverExitDelayMs = 100
    const val NotificationHoldMs = 4_500
    const val CodeBlockFeedbackHoldMs = 2_000
    const val CountdownTickMs = 250
    const val CountUpCelebrateHoldMs = 900
    const val CountUpSparkleStaggerMs = 60
    const val UploadSimulationIntervalMs = 220
    const val CarouselIntervalMs = 3_000
    const val CarouselMinimumIntervalMs = 1_000
}
