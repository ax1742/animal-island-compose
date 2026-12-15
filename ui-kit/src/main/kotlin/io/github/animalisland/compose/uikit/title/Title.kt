package io.github.animalisland.compose.uikit.title

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.CardTone
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandTitleStyles
import io.github.animalisland.compose.tokens.TitlePalette
import io.github.animalisland.compose.tokens.TitleVariant
import io.github.animalisland.compose.tokens.islandTokens

private val LocalTitleText = staticCompositionLocalOf { TextStyle.Default }

@Composable
fun Title(
    modifier: Modifier = Modifier,
    size: IslandSize = IslandSize.Middle,
    color: CardTone = CardTone.Default,
    variant: TitleVariant = TitleVariant.Ribbon,
    asHeading: Boolean = true,
    content: @Composable () -> Unit,
) {
    val typography = islandTokens.typography
    val palette = IslandTitleStyles.tones.getValue(color)
    val font = IslandTitleStyles.font(size)
    val em = with(LocalDensity.current) { font.toDp() }
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        if (hovered && variant != TitleVariant.Ribbon) IslandTitleStyles.hoverScale else 1f,
        islandAnimationSpec(IslandTransition.Tag), label = "Title hover",
    )
    val labelStyle = typography.style(font, FontWeight.Black)
        .copy(color = palette.text, lineHeight = font, letterSpacing = font * 0.04f)
    val semantics = if (asHeading) Modifier.semantics(mergeDescendants = true) { heading() } else Modifier
    Box(modifier.then(semantics).hoverable(source).graphicsLayer { scaleX = scale; scaleY = scale }
        .padding(horizontal = em * 0.6f, vertical = em * 0.32f)) {
        Box(
            Modifier.heightIn(min = em * if (variant == TitleVariant.Layer) 2.1f else 2f)
                .drawBehind { drawTitlePaper(variant, palette, em.toPx()) }
                .padding(horizontal = em * 1.6f),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalTitleText provides labelStyle) { content() }
        }
    }
}

private fun DrawScope.drawTitlePaper(variant: TitleVariant, palette: TitlePalette, unit: Float) {
    val w = size.width
    val h = size.height
    when (variant) {
        TitleVariant.Ribbon -> {
            val a = 0.6f * unit
            val backY = h - 1.3f * unit
            val tailY = h + 0.4f * unit
            val tip = 1.7f * unit
            polygon(palette.back, Offset(-a, backY), Offset(tip - a, backY), Offset(tip - a, tailY),
                Offset(-a, tailY), Offset(tip * 0.3f - a, (backY + tailY) / 2))
            polygon(palette.back, Offset(w + a, backY), Offset(w + a - tip, backY), Offset(w + a - tip, tailY),
                Offset(w + a, tailY), Offset(w + a - tip * 0.3f, (backY + tailY) / 2))
            polygon(palette.fold, Offset(0.15f * unit, h), Offset(1.10f * unit, h), Offset(1.10f * unit, h + 0.45f * unit))
            polygon(palette.fold, Offset(w - 0.15f * unit, h), Offset(w - 1.10f * unit, h), Offset(w - 1.10f * unit, h + 0.45f * unit))
            drawRoundRect(palette.front, Offset(0.1f * unit, 0f), Size((w - 0.2f * unit).coerceAtLeast(0f), h), CornerRadius(0.2f * unit))
        }
        TitleVariant.Layer -> {
            drawRoundRect(palette.back, Offset(-0.26f * unit, -0.30f * unit), Size((w - 0.39f * unit).coerceAtLeast(0f), h + 0.3f * unit), CornerRadius(0.35f * unit))
            drawRoundRect(palette.front, cornerRadius = CornerRadius(0.35f * unit))
        }
        TitleVariant.Tab -> {
            val fold = 0.9f * unit
            polygon(palette.front, Offset.Zero, Offset(w, 0f), Offset(w, h - fold), Offset(w - fold, h), Offset(0f, h))
            polygon(palette.fold, Offset(w - fold, h), Offset(w - fold, h - fold), Offset(w, h - fold))
        }
    }
}

private fun DrawScope.polygon(color: Color, first: Offset, second: Offset, third: Offset, fourth: Offset? = null, fifth: Offset? = null) {
    val path = Path()
    path.moveTo(first.x, first.y)
    listOfNotNull(second, third, fourth, fifth).forEach { path.lineTo(it.x, it.y) }
    path.close()
    drawPath(path, color)
}

@Composable
fun TitleText(value: String) = BasicText(value, style = LocalTitleText.current, maxLines = 1)

@Preview(showBackground = true)
@Composable
fun TitlePreview() {
    Title { TitleText("Animal Island") }
}
