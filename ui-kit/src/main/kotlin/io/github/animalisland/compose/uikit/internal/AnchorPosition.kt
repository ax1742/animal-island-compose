package io.github.animalisland.compose.uikit.internal

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider

internal class AnchorPosition(private val gap: Int, private val side: Boolean = false) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize,
    ): IntOffset {
        val width = popupContentSize.width
        val height = popupContentSize.height
        val below = windowSize.height - anchorBounds.bottom
        val above = anchorBounds.top
        val right = anchorBounds.right + gap
        val left = anchorBounds.left - width - gap
        val fitRight = right + width <= windowSize.width
        val fitLeft = left >= 0
        val center = anchorBounds.left + (anchorBounds.width - width) / 2
        val canSide = side && (fitRight || fitLeft)
        val x = when {
            !canSide -> center
            fitRight && layoutDirection == LayoutDirection.Ltr -> right
            fitLeft -> left
            else -> right
        }
        val y = when {
            canSide && below >= height && above >= height -> anchorBounds.top + (anchorBounds.height - height) / 2
            below < height + gap && above > below -> anchorBounds.top - height - gap
            else -> anchorBounds.bottom + gap
        }
        return IntOffset(
            x.coerceIn(0, (windowSize.width - width).coerceAtLeast(0)),
            y.coerceIn(0, (windowSize.height - height).coerceAtLeast(0)),
        )
    }
}
