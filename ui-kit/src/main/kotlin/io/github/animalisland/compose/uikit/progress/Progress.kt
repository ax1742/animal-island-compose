package io.github.animalisland.compose.uikit.progress

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandStyles
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.internal.IslandScene
import io.github.animalisland.compose.uikit.internal.WaveLayer
import kotlin.math.roundToInt

enum class ProgressVariant { SweetCorner, ForestGrove, StarryCamp, CoffeeBreak }

@Composable
fun Progress(
    percent: Float,
    modifier: Modifier = Modifier,
    size: IslandSize = IslandSize.Middle,
    showInfo: Boolean = true,
    variant: ProgressVariant? = null,
    color: Color? = null,
    wave: Boolean = false,
    animated: Boolean = true,
    infoFormat: (@Composable (Float) -> Unit)? = null,
    durationMillis: Int = IslandTimings.ProgressFill.durationMs,
    accessibilityLabel: String = "Progress",
) {
    val safe = if (percent.isNaN()) 0f else percent.coerceIn(0f, 100f)
    val fraction by animateFloatAsState(safe / 100f, islandAnimationSpec(IslandTransition.Progress,
        IslandTimings.ProgressFill.copy(durationMs = durationMillis.coerceAtLeast(0))), label = "Progress fill")
    val visuallyComplete = safe.roundToInt() == 100
    val tokens = islandTokens
    val height = when (size) {
        IslandSize.Small -> 14.dp
        IslandSize.Middle -> 24.dp
        IslandSize.Large -> 32.dp
    }
    val imageId = when (variant) {
        ProgressVariant.SweetCorner -> IslandScene.SweetCorner.resource
        ProgressVariant.CoffeeBreak -> IslandScene.CoffeeBreak.resource
        ProgressVariant.ForestGrove -> R.drawable.island_forest_grove
        ProgressVariant.StarryCamp -> R.drawable.island_starry_camp
        null -> null
    }
    val scene = if (imageId != null) ImageBitmap.imageResource(imageId) else null
    val shade = IslandStyles.progressFill(visuallyComplete)
    val shape = RoundedCornerShape(50)
    Row(modifier.fillMaxWidth().semantics {
        contentDescription = accessibilityLabel
        progressBarRangeInfo = ProgressBarRangeInfo(safe, 0f..100f)
    }, horizontalArrangement = Arrangement.spacedBy(tokens.spacing.md), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(height).clip(shape).border(2.dp, Color(0xFFE2D6BD), shape)
            .padding(2.dp).clip(shape)) {
            Canvas(Modifier.matchParentSize()) {
                drawRect(Color(0xFFF8F8F0))
                val spacing = 14.dp.toPx()
                var y = spacing / 2
                while (y < this.size.height) {
                    var x = spacing / 2
                    while (x < this.size.width) {
                        drawCircle(Color(0x1AC4B89E), 1.5.dp.toPx(), Offset(x, y))
                        x += spacing
                    }
                    y += spacing
                }
                val w = (this.size.width * fraction).coerceIn(0f, this.size.width)
                if (w > 0f) {
                    val fillHeight = this.size.height
                    val path = Path().apply {
                        addRoundRect(RoundRect(Rect(0f, 0f, w, fillHeight), CornerRadius(fillHeight / 2)))
                    }
                    clipPath(path) {
                        if (scene != null) {
                            val trackWidth = this.size.width.roundToInt().coerceAtLeast(1)
                            val scaled = (trackWidth * scene.height.toDouble() / scene.width).roundToInt().coerceAtLeast(1)
                            drawImage(scene, dstSize = IntSize(trackWidth, scaled))
                        } else if (color != null) {
                            drawRect(color)
                            drawRect(Brush.verticalGradient(
                                0f to Color.White.copy(alpha = 0.24f), 0.6f to Color.Transparent,
                                1f to Color(0x143D3428)), size = Size(w, this.size.height))
                        } else drawRect(shade, size = Size(w, this.size.height))
                        drawRect(Color.White.copy(alpha = 0.45f), size = Size(w, 2.dp.toPx().coerceAtMost(this.size.height)))
                    }
                }
            }
            if (wave && fraction > 0f) {
                WaveLayer(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(shape),
                    Color.White, animated && safe > 0f && safe < 100f)
            }
        }
        if (showInfo) Box(Modifier.widthIn(min = 44.dp), contentAlignment = Alignment.CenterEnd) {
            if (infoFormat != null) infoFormat(safe) else BasicText("${safe.roundToInt()}%",
                style = tokens.typography.style(weight = FontWeight.Bold).copy(color = Color(0xFF725D42), textAlign = TextAlign.End))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProgressPreview() {
    Progress(64f)
}
