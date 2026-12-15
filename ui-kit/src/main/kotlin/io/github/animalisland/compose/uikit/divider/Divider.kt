package io.github.animalisland.compose.uikit.divider

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.DividerType
import io.github.animalisland.compose.tokens.IslandDividerStyles
import io.github.animalisland.compose.uikit.internal.WaveLayer

@Composable
fun Divider(
    modifier: Modifier = Modifier,
    type: DividerType = DividerType.DashedBrown,
    animated: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    iconSize: Dp = IslandDividerStyles.iconSize,
    iconGap: Dp = IslandDividerStyles.iconGap,
) {
    val style = IslandDividerStyles
    val bounds = modifier.fillMaxWidth()
    if (icon != null) {
        val width = iconSize.coerceAtLeast(1.dp)
        val gap = iconGap.coerceAtLeast(0.dp)
        BoxWithConstraints(bounds.heightIn(min = style.iconAreaMin).clipToBounds().clearAndSetSemantics {}) {
            val count = if (maxWidth.value.isFinite()) (maxWidth.value / (width + gap).value).toInt().coerceIn(1, 512) else 1
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start) {
                repeat(count) { index ->
                    Box(Modifier.size(width), contentAlignment = Alignment.Center) { icon() }
                    if (index < count - 1) {
                        Box(Modifier.width(gap), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(style.linkWidth.coerceAtMost(gap), style.linkHeight).background(style.brown))
                        }
                    }
                }
            }
        }
        return
    }
    if (type == DividerType.OceanWave) {
        WaveLayer(bounds.height(style.oceanHeight), style.teal, animated)
        return
    }
    Canvas(bounds.height(style.height(type))) {
        when (type) {
            DividerType.Thin -> drawRect(style.thin)
            DividerType.DashedBrown, DividerType.Hairline -> {
                val thick = if (type == DividerType.Hairline) 1.dp.toPx() else 2.dp.toPx()
                val tile = (if (type == DividerType.Hairline) style.hairTile else style.dashTile).toPx()
                val color = if (type == DividerType.Hairline) style.hair else style.brown
                var left = (size.width % tile - tile) / 2
                while (left < size.width) {
                    val x = left.coerceAtLeast(0f)
                    val width = (left + tile / 2).coerceAtMost(size.width) - x
                    if (width > 0f) drawRect(color, Offset(x, (size.height - thick) / 2), Size(width, thick))
                    left += tile
                }
            }
            DividerType.WaveYellow, DividerType.Squiggle -> {
                val yellow = type == DividerType.WaveYellow
                val tile = (if (yellow) style.yellowTile else style.squiggleTile).toPx()
                val mid = if (yellow) size.height / 2 else size.height / 4
                val path = Path()
                var left = (size.width % tile - tile) / 2
                path.moveTo(left, mid)
                while (left < size.width) {
                    if (yellow) {
                        path.quadraticTo(left + tile / 4, 0f, left + tile / 2, mid)
                        path.quadraticTo(left + tile * 3 / 4, size.height, left + tile, mid)
                    } else {
                        path.cubicTo(left + tile / 4, mid, left + tile / 4, mid * 3, left + tile / 2, mid * 3)
                        path.cubicTo(left + tile * 3 / 4, mid * 3, left + tile * 3 / 4, mid, left + tile, mid)
                    }
                    left += tile
                }
                drawPath(path, if (yellow) style.yellow else style.teal,
                    style = Stroke(if (yellow) 2.5.dp.toPx() else 5.dp.toPx(), cap = StrokeCap.Round))
            }
            DividerType.OceanWave -> Unit
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DividerPreview() {
    Divider(Modifier.width(260.dp), DividerType.WaveYellow)
}
