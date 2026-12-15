package io.github.animalisland.compose.motion

import androidx.compose.animation.core.RepeatMode
import io.github.animalisland.compose.tokens.animation.IslandAnimationTokens
import io.github.animalisland.compose.tokens.animation.IslandEasing
import io.github.animalisland.compose.tokens.animation.IslandTiming
import io.github.animalisland.compose.tokens.animation.IslandTimings

fun IslandTransition.timing(tokens: IslandAnimationTokens): IslandTiming = when (this) {
    IslandTransition.Instant -> IslandTimings.Instant
    IslandTransition.Press, IslandTransition.Toggle -> IslandTiming(tokens.baseMs, tokens.easing)
    IslandTransition.Focus, IslandTransition.PreviewMask, IslandTransition.Scrollbar -> IslandTimings.Focus
    IslandTransition.Expand -> IslandTimings.ExpandHeight
    IslandTransition.ModalMask, IslandTransition.ListChange -> IslandTimings.CssBase
    IslandTransition.ModalPanel, IslandTransition.CardHover -> IslandTimings.CssMedium
    IslandTransition.DrawerMask -> IslandTimings.DrawerMask
    IslandTransition.DrawerPanel -> IslandTimings.DrawerPanel
    IslandTransition.Dropdown, IslandTransition.Tag, IslandTransition.UploadHover -> IslandTimings.CssShort
    IslandTransition.PickerPanel -> IslandTimings.PickerPanel
    IslandTransition.Tooltip -> IslandTimings.FixedStandardBase
    IslandTransition.Notification, IslandTransition.PreviewPanel, IslandTransition.ChartReveal,
    IslandTransition.Badge -> IslandTimings.FixedStandardBase
    IslandTransition.Page, IslandTransition.ClockEnter -> IslandTiming(tokens.slowMs, tokens.easing)
    IslandTransition.DigitRoll -> IslandTimings.FixedStandardSlow.copy(easing = tokens.easing)
    IslandTransition.Progress, IslandTransition.LoadingExit -> IslandTimings.ProgressFill
    IslandTransition.SelectionStroke -> IslandTimings.CheckStroke
    IslandTransition.SelectionSplash -> IslandTimings.SelectionSplash
    IslandTransition.LoadingReveal -> IslandTimings.LoadingReveal
    IslandTransition.LoadingEnter -> IslandTimings.Focus
    IslandTransition.ScrollToTop -> IslandTimings.BackTopScroll
    IslandTransition.BackTopControl -> IslandTimings.BackTopControl
    IslandTransition.CountValue -> IslandTimings.CountUp
    IslandTransition.Cursor -> IslandTimings.CursorSlide
    IslandTransition.Calendar -> IslandTimings.FixedStandardFast
    IslandTransition.PassThroughHover -> IslandTimings.DefaultCssFast
    IslandTransition.CountPop -> IslandTimings.CountUpPop
    IslandTransition.CountRing -> IslandTimings.CountUpRing
    IslandTransition.CountSparkle -> IslandTimings.CountUpSparkle
    IslandTransition.CountBadge -> IslandTimings.CountUpBadge
}

object IslandCycles {
    val ButtonSpin = IslandCycle(IslandTimings.ButtonSpin)
    val SwitchSpin = IslandCycle(IslandTimings.SwitchSpin)
    val UploadSpin = IslandCycle(IslandTimings.UploadSpin)
    val TableSpin = IslandCycle(IslandTimings.TableSpin)
    val TableDash = IslandCycle(IslandTimings.TableDash)
    val Shimmer = IslandCycle(IslandTimings.Shimmer)
    val WaveFront = IslandCycle(IslandTimings.WaveFront)
    val WaveBack = IslandCycle(IslandTimings.WaveBack, reverseValues = true, staticPhase = 1f)
    val SailboatBob = IslandCycle(IslandTimings.SailboatBob, RepeatMode.Reverse)
    val SailboatWave = IslandCycle(IslandTimings.SailboatWave)
    val LeafWiggle = IslandCycle(IslandTimings.LeafWiggle)
    val ClockBlink = IslandCycle(IslandTimings.ClockBlink, staticPhase = 1f, shape = IslandCycleShape.Blink)
    val SnowFall = IslandCycle(
        IslandTiming(IslandTimings.SnowFallMinMs, IslandEasing.Linear),
        staticPhase = 0.5f,
    )
}

object IslandFrames {
    val CountdownShake = listOf(
        IslandMotionFrame(0f, 0f), IslandMotionFrame(0.06f, -1f), IslandMotionFrame(0.12f, 1f),
        IslandMotionFrame(0.18f, -1f), IslandMotionFrame(0.24f, 1f), IslandMotionFrame(0.30f, 0f),
        IslandMotionFrame(1f, 0f),
    )
    val RatePop = listOf(IslandMotionFrame(0f, 0.55f), IslandMotionFrame(0.6f, 1.15f), IslandMotionFrame(1f, 1f))
    val CountUpScale = listOf(
        IslandMotionFrame(0f, 1f), IslandMotionFrame(0.16f, 1.14f), IslandMotionFrame(0.34f, 0.98f),
        IslandMotionFrame(0.52f, 1.08f), IslandMotionFrame(0.72f, 0.99f), IslandMotionFrame(1f, 1f),
    )
}
