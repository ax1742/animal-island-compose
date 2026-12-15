package io.github.animalisland.compose.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

enum class IslandSize { Small, Middle, Large }

@Immutable
data class IslandControlStyle(
    val height: Dp,
    val horizontalPadding: Dp,
    val cornerRadius: Dp,
    val fontSize: TextUnit,
)

object IslandStyles {
    // Middle Button uses its own metrics. The other sizes inherit specific theme values.
    fun button(size: IslandSize, tokens: IslandTokens): IslandControlStyle = when (size) {
        IslandSize.Small -> IslandControlStyle(
            tokens.controlHeights.small, tokens.spacing.lg, tokens.borders.radiusSmall, tokens.typography.smallSize,
        )
        IslandSize.Middle -> IslandControlStyle(45.dp, 20.dp, 50.dp, tokens.typography.baseSize)
        IslandSize.Large -> IslandControlStyle(
            tokens.controlHeights.large, 32.dp, tokens.borders.radiusLarge, tokens.typography.largeSize,
        )
    }

    fun input(size: IslandSize, tokens: IslandTokens): IslandControlStyle = when (size) {
        IslandSize.Small -> IslandControlStyle(tokens.controlHeights.small, 14.dp, 40.dp, tokens.typography.smallSize)
        IslandSize.Middle -> IslandControlStyle(tokens.controlHeights.base, 18.dp, 50.dp, tokens.typography.baseSize)
        IslandSize.Large -> IslandControlStyle(tokens.controlHeights.large, 22.dp, 50.dp, tokens.typography.largeSize)
    }

    fun pickerTrigger(size: IslandSize): IslandControlStyle = input(size, IslandThemes.Default).copy(cornerRadius = 50.dp)

    val primaryButtonShadows = PrimaryButtonShadows(
        rest = hardShadow(5.dp),
        hover = hardShadow(6.dp),
        pressed = hardShadow(1.dp),
    )

    fun progressFill(complete: Boolean): Brush = if (complete) {
        Brush.verticalGradient(0f to Color(0xFF7FE0D5), 1f to Color(0xFF3DD4C6))
    } else {
        Brush.verticalGradient(0f to Color(0xFF3DD4C6), 0.6f to Color(0xFF19C8B9), 1f to Color(0xFF14B6A8))
    }

    private fun hardShadow(offsetY: Dp) = IslandShadow(0.dp, offsetY, 0.dp, 0.dp, Color(0xFFBDAEA0))
}

@Immutable
data class PrimaryButtonShadows(val rest: IslandShadow, val hover: IslandShadow, val pressed: IslandShadow)

object IslandIconSize {
    val buttonLoading = 28.dp
    val collapseFish = 20.dp
    val tooltipArrow = 8.dp
    val islandTooltipArrow = 10.dp
}

object IslandBreakpoints {
    val narrowViewportMax = 480.dp
}

object IslandOverlayOrder {
    const val PaginationOptions = 10f
    const val AnchoredHint = 100f
    const val Modal = 1000f
    const val DrawerPanel = 1001f
    const val Notification = 2000f
    const val Loading = 3000f
}

object IslandAndroidLayout {
    val minimumInteractiveTarget = 48.dp
}
