package io.github.animalisland.compose.uikit.drawer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.LocalIslandMotionSettings
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.cursor.Cursor
import io.github.animalisland.compose.uikit.internal.IslandDialogLayer
import io.github.animalisland.compose.uikit.internal.IslandInitialFocus

enum class DrawerPlacement(internal val x: Int, internal val y: Int, internal val alignment: Alignment) {
    Left(-1, 0, Alignment.CenterStart), Right(1, 0, Alignment.CenterEnd),
    Top(0, -1, Alignment.TopCenter), Bottom(0, 1, Alignment.BottomCenter),
}

/** Apply to the app content behind its Drawer to opt into the shared depth animation. */
@Composable
fun DrawerBackground(open: Boolean, modifier: Modifier = Modifier, enabled: Boolean = true,
    content: @Composable () -> Unit) {
    val motion = LocalIslandMotionSettings.current.enabled &&
        (rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f) > 0
    val progress by animateFloatAsState(if (open && enabled && motion) 1f else 0f,
        islandAnimationSpec(IslandTransition.DrawerPanel), label = "Drawer background depth")
    Box(modifier.graphicsLayer {
        val zoom = 1f - (1f - IslandTimings.DrawerBackgroundScale) * progress
        scaleX = zoom
        scaleY = zoom
        shape = RoundedCornerShape((IslandTimings.DrawerBackgroundRadiusDp * progress).dp)
        clip = progress > 0
    }) { content() }
}

@Composable
fun Drawer(
    open: Boolean, modifier: Modifier = Modifier, title: (@Composable () -> Unit)? = null,
    placement: DrawerPlacement = DrawerPlacement.Right, width: Dp = 378.dp, height: Dp = 300.dp,
    maskClosable: Boolean = true, pushBackground: Boolean = true, footer: (@Composable () -> Unit)? = null,
    onClose: (() -> Unit)? = null, maskModifier: Modifier = Modifier, maskColor: Color = Color(0x2E000000),
    accessibilityLabel: String = "抽屉", returnFocus: FocusRequester? = null,
    background: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit,
) {
    background?.let { DrawerBackground(open, enabled = pushBackground, content = it) }
    IslandDialogLayer(open, { onClose?.invoke() }, maskClosable, maskColor, maskModifier,
        IslandTransition.DrawerMask, IslandTransition.DrawerPanel, accessibilityLabel, returnFocus) { progress ->
        val tokens = islandTokens
        val horizontal = placement.x != 0
        val widthLimit = (maxWidth - 32.dp).coerceAtLeast(1.dp)
        val heightLimit = (maxHeight - 32.dp).coerceAtLeast(1.dp)
        val dimensions = if (horizontal) Modifier.width(width.coerceIn(1.dp, widthLimit)).fillMaxHeight()
            else Modifier.fillMaxWidth().height(height.coerceIn(1.dp, heightLimit))
        val shape = when (placement) {
            DrawerPlacement.Left -> RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)
            DrawerPlacement.Right -> RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
            DrawerPlacement.Top -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
            DrawerPlacement.Bottom -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        }
        val focus = remember { FocusRequester() }
        IslandInitialFocus(open, focus)
        Box(Modifier.align(placement.alignment).then(dimensions).graphicsLayer {
            translationX = size.width * placement.x * (1 - progress)
            translationY = size.height * placement.y * (1 - progress)
        }.shadow(12.dp, shape, clip = true).background(tokens.colors.background, shape)
            .pointerInput(Unit) { detectTapGestures { } }.then(modifier)) {
            Cursor {
                Column(Modifier.fillMaxHeight().fillMaxWidth().padding(24.dp)
                    .then(if (title == null) Modifier.focusRequester(focus).focusable() else Modifier),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (title != null) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).semantics { heading() }) { title() }
                        Box(Modifier.size(48.dp).focusRequester(focus).islandAction { onClose?.invoke() }
                            .semantics { contentDescription = "关闭" }, contentAlignment = Alignment.Center) {
                            BasicText("×", style = tokens.typography.style(size = 22.sp).copy(color = tokens.colors.text))
                        }
                    }
                    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()), content = content)
                    footer?.invoke()
                }
            }
        }
    }

}

@Preview
@Composable
private fun DrawerPreview() {
    Drawer(true, title = { BasicText("Island drawer", style = islandTokens.typography.style(weight = FontWeight.Bold)) }) {
        BasicText("Drawer contents")
    }
}
