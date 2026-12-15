package io.github.animalisland.compose.motion

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.VectorConverter
import io.github.animalisland.compose.tokens.animation.IslandAnimationTokens
import io.github.animalisland.compose.tokens.animation.IslandEasing
import io.github.animalisland.compose.tokens.animation.IslandTiming
import io.github.animalisland.compose.tokens.animation.IslandTimings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandMotionTest {
    @Test
    fun runtimeTokenOverridesDoNotChangeFixedCssTimings() {
        val theme = IslandAnimationTokens(baseMs = 333, slowMs = 444, easing = IslandEasing.Linear)
        assertEquals(IslandTiming(333, IslandEasing.Linear), IslandTransition.Press.timing(theme))
        assertEquals(IslandTiming(444, IslandEasing.Linear), IslandTransition.Page.timing(theme))
        assertEquals(IslandTiming(350, IslandEasing.Linear), IslandTransition.DigitRoll.timing(theme))
        assertEquals(IslandTimings.FixedStandardBase, IslandTransition.Tooltip.timing(theme))
        assertEquals(IslandTimings.DrawerPanel, IslandTransition.DrawerPanel.timing(theme))
    }

    @Test
    fun previewSlowdownAppliesToDurationAndDelayOnce() {
        val spec = IslandTimings.CheckStroke.spec<Float>(IslandMotionSettings(previewDurationMultiplier = 2f))
        assertTrue(spec is TweenSpec)
        spec as TweenSpec
        assertEquals(600, spec.durationMillis)
        assertEquals(400, spec.delay)
    }

    @Test
    fun disablingMotionSnapsFiniteTimingKeyframesAndSpring() {
        val off = IslandMotionSettings(enabled = false)
        assertTrue(IslandTimings.DrawerPanel.spec<Float>(off) is SnapSpec)
        assertTrue(IslandTimings.CountUpPop.frameSpec(IslandFrames.CountUpScale, off) is SnapSpec)
        assertTrue(IslandTimings.AndroidSpring.spec<Float>(off) is SnapSpec)
    }

    @Test
    fun countdownShakeFramesMatchTheSpecifiedCycle() {
        val shake = countdownShake(urgent = true)
        val converter = Float.VectorConverter
        val spec = shake.timing.frameSpec(IslandFrames.CountdownShake).vectorize(converter)
        val zero = converter.convertToVector(0f)
        assertEquals(-1f, spec.getValueFromNanos(39_000_000L, zero, zero, zero).value, 0.001f)
        assertEquals(1f, spec.getValueFromNanos(78_000_000L, zero, zero, zero).value, 0.001f)
        assertEquals(0f, spec.getValueFromNanos(195_000_000L, zero, zero, zero).value, 0.001f)
    }
}
