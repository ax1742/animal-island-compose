package io.github.animalisland.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale

/** Phase resumes on the next visible frame without charging elapsed offscreen time. */
@Composable
fun rememberRetainedLinearPhase(cycle: IslandCycle, animated: Boolean, visible: Boolean): State<Float> {
    val settings = LocalIslandMotionSettings.current
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val initial = if (cycle.reverseValues) 1f else 0f
    val phase = remember(cycle, initial) { mutableFloatStateOf(initial) }
    val runs = animated && settings.enabled && scale > 0f && cycle.timing.durationMs > 0
    val duration = settings.scale(cycle.timing.durationMs).coerceAtLeast(1) * 1_000_000.0 * scale
    LaunchedEffect(runs, visible, duration, cycle.reverseValues) {
        if (!runs || !visible) return@LaunchedEffect
        var previous: Long? = null
        while (true) {
            withFrameNanos { now ->
                val last = previous
                if (last != null) {
                    val delta = ((now - last) / duration).toFloat()
                    val direction = if (cycle.reverseValues) -1f else 1f
                    phase.floatValue = ((phase.floatValue + direction * delta) % 1f + 1f) % 1f
                }
                previous = now
            }
        }
    }
    return if (runs) phase else rememberUpdatedState(cycle.staticPhase)
}
