package io.github.animalisland.compose.uikit.card

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.CardTone
import io.github.animalisland.compose.tokens.CardType
import io.github.animalisland.compose.tokens.IslandCardStyles
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.background.drawDots

val LocalCardContentColor = staticCompositionLocalOf { Color(0xFF725D42) }

@Composable
fun Card(
    modifier: Modifier = Modifier,
    type: CardType = CardType.Default,
    color: CardTone = CardTone.Default,
    pattern: CardTone? = null,
    hoverable: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val style = IslandCardStyles
    val dashed = type == CardType.Dashed
    val offset by animateDpAsState(
        if (hoverable && hovered && !dashed) style.hoverOffset else 0.dp,
        islandAnimationSpec(IslandTransition.CardHover), label = "Card hover",
    )
    val border by animateColorAsState(
        if (hoverable && hovered && dashed) style.dashedHoverBorder else style.dashedBorder,
        islandAnimationSpec(IslandTransition.CardHover), label = "Card dashed border",
    )
    val palette = style.palette.getValue(color)
    val dots = pattern?.let { style.pattern[it] }
    val fill by animateColorAsState(
        dots?.base ?: if (dashed && color == CardTone.Default) style.dashedBase else palette.background,
        islandAnimationSpec(IslandTransition.CardHover), label = "Card fill",
    )
    val actions = if (onClick != null) {
        Modifier.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
    } else if (hoverable) Modifier.hoverable(interaction) else Modifier
    val shape = RoundedCornerShape(style.radius)
    CompositionLocalProvider(LocalCardContentColor provides palette.foreground) {
        Box(
            modifier.fillMaxWidth().graphicsLayer { translationY = offset.toPx() }
                .clip(shape).background(fill)
                .drawWithContent {
                    if (dots != null) drawDots(dots.copy(base = fill))
                    drawContent()
                    if (dashed && size.minDimension > 2.dp.toPx()) {
                        val width = 2.dp.toPx()
                        val inset = width / 2
                        drawRoundRect(border, Offset(inset, inset), Size(size.width - width, size.height - width),
                            CornerRadius((style.radius.toPx() - inset).coerceAtLeast(0f)),
                            style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))))
                    }
                }
                .then(if (hoverable) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
                .then(actions).padding(horizontal = style.horizontal, vertical = style.vertical),
        ) { content() }
    }
}

@Composable
fun CardText(text: String) {
    BasicText(text, style = islandTokens.typography.style(weight = FontWeight.Medium).copy(color = LocalCardContentColor.current))
}

@Preview
@Composable
fun CardPreview() {
    Card(pattern = CardTone.AppPink) { CardText("Pattern card") }
}
