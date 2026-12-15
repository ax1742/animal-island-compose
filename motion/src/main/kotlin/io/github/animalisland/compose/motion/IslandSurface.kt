package io.github.animalisland.compose.motion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.islandTokens

/**
 * Use the same outline for the surface and its indication. Apply any shadow
 * before this modifier, and content padding after it. Gesture cancellation, focus,
 * enabled state and accessibility activation stay with Foundation.
 */
@Composable
fun Modifier.islandAction(
    shape: Shape = CircleShape,
    background: Color = Color.Unspecified,
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier {
    // Keep the event stream through a theme/motion change initiated by this control.
    // Read interaction state at draw time, so a release only invalidates the overlay.
    val source = remember { MutableInteractionSource() }
    val pressed = source.collectIsPressedAsState()
    val touching = remember { mutableStateOf(false) }
    val focused = source.collectIsFocusedAsState()
    val hovered = source.collectIsHoveredAsState()
    val colors = islandTokens.colors
    return this
        .then(if (background == Color.Unspecified) Modifier else Modifier.background(background, shape))
        // Inside a scrollable parent, Foundation delays press interactions. A
        // delayed event must never outlive the physical pointer. Observe only,
        // without consuming the down, scroll, cancel or release event.
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                touching.value = true
                try {
                    waitForUpOrCancellation()
                } finally {
                    touching.value = false
                }
            }
        }
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            onDrawWithContent {
                drawContent()
                if (enabled) {
                    when {
                        pressed.value && (touching.value || focused.value) -> drawOutline(outline, colors.actionPressed)
                        focused.value || hovered.value -> drawOutline(outline, colors.actionHighlight)
                    }
                }
            }
        }
        .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
}

/** CSS zero-blur box shadow. Keep the interior clear even for translucent surfaces. */
fun Modifier.islandHardShadow(shape: Shape, color: Color, depth: Dp): Modifier {
    if (color.alpha == 0f || depth == 0.dp) return this
    return drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = Path().apply { addOutline(outline) }
        val offset = depth.toPx()
        onDrawBehind {
            clipPath(path, ClipOp.Difference) {
                translate(top = offset) { drawOutline(outline, color) }
            }
        }
    }
}
