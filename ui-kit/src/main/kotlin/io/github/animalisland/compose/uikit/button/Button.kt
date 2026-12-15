package io.github.animalisland.compose.uikit.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.islandHardShadow
import io.github.animalisland.compose.motion.rememberIslandCyclePhase
import io.github.animalisland.compose.tokens.ButtonType
import io.github.animalisland.compose.tokens.ControlInteraction
import io.github.animalisland.compose.tokens.IslandAndroidLayout
import io.github.animalisland.compose.tokens.IslandButtonStyles
import io.github.animalisland.compose.tokens.IslandIconSize
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandStyles
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R

enum class ButtonAction { Button, Submit, Reset }

data class ButtonFormActions(val submit: () -> Unit, val reset: () -> Unit)

val LocalButtonFormActions = staticCompositionLocalOf<ButtonFormActions?> { null }

data class ButtonContentStyle(val color: Color, val textStyle: TextStyle)

val LocalButtonContentStyle = staticCompositionLocalOf { ButtonContentStyle(Color.Unspecified, TextStyle.Default) }

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: ButtonType = ButtonType.Default,
    buttonSize: IslandSize = IslandSize.Middle,
    danger: Boolean = false,
    ghost: Boolean = false,
    block: Boolean = false,
    loading: Boolean = false,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    action: ButtonAction = ButtonAction.Button,
    accessibilityLabel: String? = null,
    loadingDescription: String = "Loading",
    content: @Composable () -> Unit,
) {
    val tokens = islandTokens
    val styles = IslandStyles.button(buttonSize, tokens)
    val form = LocalButtonFormActions.current
    val activate = {
        onClick()
        when (action) {
            ButtonAction.Button -> Unit
            ButtonAction.Submit -> form?.submit?.invoke()
            ButtonAction.Reset -> form?.reset?.invoke()
        }
        Unit
    }
    val source = remember { MutableInteractionSource() }
    val held by source.collectIsPressedAsState()
    val hovering by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val state = when {
        held -> ControlInteraction.Pressed
        hovering -> ControlInteraction.Hover
        else -> ControlInteraction.Rest
    }
    val visual = IslandButtonStyles.resolve(tokens, type, state, danger, ghost, disabled, loading)
    val tone by animateColorAsState(visual.foreground, islandAnimationSpec(IslandTransition.Press), label = "Button foreground")
    val fill by animateColorAsState(visual.background, islandAnimationSpec(IslandTransition.Press), label = "Button fill")
    val border by animateColorAsState(visual.border, islandAnimationSpec(IslandTransition.Press), label = "Button border")
    val borderWidth by animateDpAsState(visual.borderWidth, islandAnimationSpec(IslandTransition.Press), label = "Button border width")
    val offset by animateDpAsState(visual.offsetY, islandAnimationSpec(IslandTransition.Press), label = "Button press")
    val shadowOffset by animateDpAsState(visual.shadow.offsetY, islandAnimationSpec(IslandTransition.Press), label = "Button shadow offset")
    val shadowColor by animateColorAsState(visual.shadow.color, islandAnimationSpec(IslandTransition.Press), label = "Button shadow")
    val blur by animateDpAsState(visual.shadow.blur, islandAnimationSpec(IslandTransition.Press), label = "Button shadow blur")
    val alpha by animateFloatAsState(visual.opacity, islandAnimationSpec(IslandTransition.Press), label = "Button opacity")
    val shape = RoundedCornerShape(styles.cornerRadius)
    val shadow = if (blur > 0.dp) {
        Modifier.dropShadow(shape, Shadow(blur, shadowColor, offset = DpOffset(0.dp, shadowOffset)))
    } else {
        Modifier.islandHardShadow(shape, shadowColor, shadowOffset)
    }
    val outline by animateColorAsState(
        if (focused && !disabled) tokens.colors.primary.normal else Color.Transparent,
        islandAnimationSpec(IslandTransition.Focus),
        label = "Button focus",
    )
    val interaction = if (loading && !disabled) {
        Modifier.onKeyEvent {
            when (it.key) {
                Key.Enter, Key.NumPadEnter, Key.Spacebar, Key.DirectionCenter -> {
                    if (it.type == KeyEventType.KeyUp) activate()
                    true
                }
                else -> false
            }
        }.focusable(interactionSource = source).semantics(mergeDescendants = true) {
            role = Role.Button
            onClick { activate(); true }
        }
    } else {
        Modifier.clickable(interactionSource = source, indication = null, enabled = !disabled, role = Role.Button, onClick = activate)
    }

    Box(
        modifier = modifier
            .then(if (block) Modifier.fillMaxWidth() else Modifier)
            .sizeIn(minWidth = IslandAndroidLayout.minimumInteractiveTarget, minHeight = IslandAndroidLayout.minimumInteractiveTarget)
            .semantics {
                if (accessibilityLabel != null) contentDescription = accessibilityLabel
                if (loading) stateDescription = loadingDescription
            }
            .then(interaction),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = (if (block) Modifier.fillMaxWidth() else Modifier)
                .heightIn(min = styles.height)
                .graphicsLayer { translationY = offset.toPx(); this.alpha = alpha }
                .then(shadow)
                .background(fill, shape)
                .drawWithContent {
                    drawContent()
                    val maxRadius = size.minDimension / 2
                    val radius = styles.cornerRadius.toPx().coerceAtMost(maxRadius)
                    val stroke = borderWidth.toPx().coerceAtMost(size.minDimension)
                    if (stroke > 0f && border.alpha > 0f) {
                        val inset = stroke / 2
                        val dash = if (visual.dashed) {
                            PathEffect.dashPathEffect(floatArrayOf(IslandButtonStyles.dashLength.toPx(), IslandButtonStyles.dashGap.toPx()))
                        } else null
                        drawRoundRect(
                            color = border,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke),
                            cornerRadius = CornerRadius((radius - inset).coerceAtLeast(0f)),
                            style = Stroke(stroke, pathEffect = dash),
                        )
                    }
                    if (outline.alpha > 0f) {
                        val width = IslandButtonStyles.focusWidth.toPx()
                        val outside = IslandButtonStyles.focusGap.toPx() + width / 2
                        drawRoundRect(
                            color = outline,
                            topLeft = Offset(-outside, -outside),
                            size = Size(size.width + 2 * outside, size.height + 2 * outside),
                            cornerRadius = CornerRadius(radius + outside),
                            style = Stroke(width),
                        )
                    }
                }
                .padding(horizontal = styles.horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val text = tokens.typography.style(size = styles.fontSize, weight = FontWeight.SemiBold)
                .copy(lineHeight = styles.fontSize, letterSpacing = styles.fontSize * 0.02f, color = tone)
            CompositionLocalProvider(LocalButtonContentStyle provides ButtonContentStyle(tone, text)) {
                if (loading) LoadingDonut() else icon?.invoke()
                content()
            }
        }
    }
}

@Composable
fun ButtonText(text: String, modifier: Modifier = Modifier) {
    BasicText(text, modifier = modifier, style = LocalButtonContentStyle.current.textStyle, maxLines = 1)
}

@Composable
private fun LoadingDonut() {
    val phase by rememberIslandCyclePhase(IslandCycles.ButtonSpin, running = true, label = "Button donut")
    Image(
        painter = painterResource(R.drawable.island_donut),
        contentDescription = null,
        modifier = Modifier.size(IslandIconSize.buttonLoading).graphicsLayer { rotationZ = phase * 360f },
    )
}

@Preview(showBackground = true)
@Composable
fun ButtonPreview() {
    Button(onClick = {}, type = ButtonType.Primary) { ButtonText("Hello, island") }
}
