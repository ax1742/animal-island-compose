package io.github.animalisland.compose.uikit.modal

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.tokens.ButtonType
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonText
import io.github.animalisland.compose.uikit.cursor.Cursor
import io.github.animalisland.compose.uikit.internal.IslandDialogLayer
import io.github.animalisland.compose.uikit.internal.IslandInitialFocus
import io.github.animalisland.compose.uikit.tooltip.IslandBubbleShape
import io.github.animalisland.compose.uikit.typewriter.Typewriter

enum class ModalVariant { Default, Game }

@Composable
fun Modal(
    open: Boolean, modifier: Modifier = Modifier, variant: ModalVariant = ModalVariant.Game,
    title: (@Composable () -> Unit)? = null, width: Dp = 520.dp, maskClosable: Boolean = true,
    footer: (@Composable () -> Unit)? = null, showFooter: Boolean = true,
    onClose: (() -> Unit)? = null, onOk: (() -> Unit)? = null, bodyText: AnnotatedString? = null,
    typeSpeedMillis: Int = IslandTimings.ModalTypewriterStepMs, typewriter: Boolean = true,
    maskModifier: Modifier = Modifier, maskColor: Color? = null, accessibilityLabel: String = "对话框",
    returnFocus: FocusRequester? = null, content: (@Composable () -> Unit)? = null,
) {
    val tokens = islandTokens
    var replay by remember { mutableIntStateOf(0) }
    LaunchedEffect(open) {
        if (open) replay++
    }
    IslandDialogLayer(open, { onClose?.invoke() }, maskClosable, maskColor ?: tokens.colors.mask, maskModifier,
        IslandTransition.ModalMask, IslandTransition.ModalPanel, accessibilityLabel, returnFocus) { progress ->
        val game = variant == ModalVariant.Game
        val shape = if (game) IslandBubbleShape else RoundedCornerShape(22.dp)
        val horizontal = if (game && maxWidth > 440.dp) 48.dp else if (maxWidth > 320.dp) 34.dp else 22.dp
        val vertical = if (game && maxHeight > 500.dp) 38.dp else 24.dp
        val first = remember { FocusRequester() }
        IslandInitialFocus(open, first)
        Box(Modifier.align(Alignment.Center).width(width.coerceIn(1.dp, (maxWidth - 32.dp).coerceAtLeast(1.dp)))
            .heightIn(max = (maxHeight - 40.dp).coerceAtLeast(1.dp)).graphicsLayer {
                alpha = progress
                val growth = IslandTimings.ModalStartScale + (1 - IslandTimings.ModalStartScale) * progress
                scaleX = growth
                scaleY = growth
            }.shadow(12.dp, shape, clip = true)
            .background(Color(0xFFF7F3DF), shape).pointerInput(Unit) { detectTapGestures { } }.then(modifier)) {
            Cursor {
                Column(Modifier.fillMaxWidth().padding(horizontal = horizontal, vertical = vertical)
                    .then(if (footer != null || !showFooter) Modifier.focusRequester(first).focusable() else Modifier),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    title?.let { Box(Modifier.semantics { heading() }) { it() } }
                    Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val style = tokens.typography.style(size = 20.sp, weight = FontWeight.SemiBold).copy(color = Color(0xFF725D42))
                        bodyText?.let {
                            if (typewriter) Typewriter(it, speedMs = typeSpeedMillis, trigger = replay, style = style)
                            else BasicText(it, style = style)
                        }
                        content?.invoke()
                    }
                    if (showFooter) {
                        if (footer != null) footer()
                        else FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onClose?.invoke() }, modifier = Modifier.focusRequester(first), type = ButtonType.Primary) {
                                ButtonText("取消")
                            }
                            Button(onClick = { onOk?.invoke() }, type = ButtonType.Primary) { ButtonText("确定") }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ModalPreview() {
    Modal(true, title = { BasicText("Island modal") }, bodyText = AnnotatedString("Welcome to the island."))
}
