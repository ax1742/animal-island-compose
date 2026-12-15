package io.github.animalisland.compose.uikit.internal

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalWindowInfo
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.rememberRetainedLinearPhase
import io.github.animalisland.compose.tokens.IslandDividerStyles

@Composable
internal fun WaveLayer(modifier: Modifier, color: Color, animated: Boolean) {
    var shown by remember { mutableStateOf(false) }
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    val front by rememberRetainedLinearPhase(IslandCycles.WaveFront, animated, shown && windowFocused)
    val rear by rememberRetainedLinearPhase(IslandCycles.WaveBack, animated, shown && windowFocused)
    Canvas(
        modifier.clipToBounds().onGloballyPositioned {
            val bounds = it.boundsInWindow()
            shown = bounds.width > 0f && bounds.height > 0f
        },
    ) {
        val tile = IslandDividerStyles.waveTile.toPx()
        drawWave(color.copy(alpha = color.alpha * 0.28f), tile, -tile * front, 0f)
        drawWave(color.copy(alpha = color.alpha * 0.48f), tile, -tile * (rear + 0.25f), size.height * 0.20f)
    }
}

private fun DrawScope.drawWave(color: Color, tile: Float, start: Float, top: Float) {
    val h = size.height - top
    var left = start
    val path = Path().apply {
        moveTo(left, top + h / 2)
        while (left <= size.width) {
            cubicTo(left + tile / 8, top + h / 6, left + tile * 3 / 8, top + h / 6, left + tile / 2, top + h / 2)
            cubicTo(left + tile * 5 / 8, top + h * 5 / 6, left + tile * 7 / 8, top + h * 5 / 6, left + tile, top + h / 2)
            left += tile
        }
        lineTo(left, size.height)
        lineTo(start, size.height)
        close()
    }
    drawPath(path, color)
}
