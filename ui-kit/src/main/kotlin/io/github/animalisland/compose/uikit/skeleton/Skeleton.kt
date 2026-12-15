package io.github.animalisland.compose.uikit.skeleton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.rememberIslandCyclePhase

enum class SkeletonVariant { Text, Circle, Rectangle, Paragraph }

sealed interface SkeletonWidth {
    data class Fixed(val width: Dp) : SkeletonWidth
    data class Fraction(val value: Float) : SkeletonWidth
}

private val defaultWidths = listOf(1f, 0.92f, 0.84f, 0.76f, 0.68f).map { SkeletonWidth.Fraction(it) }

@Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    loading: Boolean = true,
    variant: SkeletonVariant = SkeletonVariant.Text,
    active: Boolean = true,
    rows: Int = 3,
    width: SkeletonWidth = SkeletonWidth.Fraction(1f),
    rowWidths: List<SkeletonWidth> = defaultWidths,
    widthValue: Dp? = null,
    heightValue: Dp? = null,
    content: (@Composable () -> Unit)? = null,
) {
    if (!loading && content != null) {
        content()
        return
    }
    when (variant) {
        SkeletonVariant.Text -> SkeletonSurface(modifier.then(width.toModifier()).height(heightValue ?: 16.dp), active)
        SkeletonVariant.Circle -> SkeletonSurface(modifier.size(widthValue ?: heightValue ?: 44.dp), active, CircleShape)
        SkeletonVariant.Rectangle -> {
            val widthRule = widthValue?.let { Modifier.width(it) } ?: Modifier.fillMaxWidth()
            SkeletonSurface(modifier.then(widthRule).height(heightValue ?: 120.dp), active, RoundedCornerShape(18.dp))
        }
        SkeletonVariant.Paragraph -> Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(rows.coerceAtLeast(1)) { index ->
                val rule = rowWidths.getOrNull(index) ?: rowWidths.lastOrNull() ?: SkeletonWidth.Fraction(1f)
                SkeletonSurface(rule.toModifier().height(14.dp), active, color = Color(0xFFDFD9CE))
            }
        }
    }
}

internal fun SkeletonWidth.toModifier(): Modifier = when (this) {
    is SkeletonWidth.Fixed -> Modifier.width(width)
    is SkeletonWidth.Fraction -> Modifier.fillMaxWidth(if (value.isFinite()) value.coerceIn(0f, 1f) else 1f)
}

@Composable
internal fun SkeletonSurface(
    modifier: Modifier,
    active: Boolean,
    shape: Shape = RoundedCornerShape(12.dp),
    color: Color = Color(0xFFEAE5DB),
) {
    val shimmer by rememberIslandCyclePhase(IslandCycles.Shimmer, active, label = "Skeleton shimmer")
    Box(modifier.clip(shape).drawBehind {
        drawRect(color)
        if (active && shimmer > 0f && shimmer < 1f && size.width > 0) {
            val x = (2f * shimmer - 1f) * size.width
            drawRect(
                brush = Brush.linearGradient(listOf(Color.Transparent, Color(0x2EFFFAEB), Color(0x8CFFFCF2),
                    Color(0x2EFFFAEB), Color.Transparent), start = Offset(x, 0f), end = Offset(x + size.width, 0f)),
                topLeft = Offset(x, 0f), size = Size(size.width, size.height),
            )
        }
    }.clearAndSetSemantics { hideFromAccessibility() })
}

@Preview(showBackground = true)
@Composable
fun SkeletonPreview() {
    Skeleton(Modifier.width(190.dp), variant = SkeletonVariant.Paragraph)
}
