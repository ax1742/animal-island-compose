package io.github.animalisland.compose.uikit.tag

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.TagColor
import io.github.animalisland.compose.tokens.TagSize
import io.github.animalisland.compose.tokens.TagStyles
import io.github.animalisland.compose.tokens.TagVariant
import io.github.animalisland.compose.tokens.islandTokens

@Composable
fun Tag(
    text: String, modifier: Modifier = Modifier, size: TagSize = TagSize.Medium,
    variant: TagVariant = TagVariant.Soft, color: TagColor = TagColor.Default, closable: Boolean = false,
    onClose: (() -> Unit)? = null, onClick: (() -> Unit)? = null, disabled: Boolean = false,
) = Tag(modifier, size, variant, color, closable, onClose, onClick, disabled) { ink ->
    BasicText(text, style = islandTokens.typography.style(size = size.font.sp).copy(color = ink), maxLines = 1)
}

@Composable
fun Tag(
    modifier: Modifier = Modifier, size: TagSize = TagSize.Medium, variant: TagVariant = TagVariant.Soft,
    color: TagColor = TagColor.Default, closable: Boolean = false, onClose: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null, disabled: Boolean = false, content: @Composable (Color) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val enabled = onClick != null && !disabled
    val lifted by animateFloatAsState(if (hovered && enabled && !pressed) 1f else 0f,
        islandAnimationSpec(IslandTransition.Tag), label = "Tag lift")
    val fill by animateColorAsState(TagStyles.fill(variant, color), islandAnimationSpec(IslandTransition.Tag), label = "Tag fill")
    val ink = TagStyles.text(variant, color)
    val frame = TagStyles.border(variant, color)
    Row(modifier.graphicsLayer {
        alpha = if (disabled) 0.5f else 1f
        translationY = -lifted.dp.toPx()
    }.shadow((2f * lifted).dp, CircleShape, clip = false).background(fill, CircleShape)
        .then(when {
            focused -> Modifier.border(2.dp, TagStyles.focusColor, CircleShape)
            variant == TagVariant.Dashed -> Modifier.drawBehind {
                val line = TagStyles.borderWidth.toPx()
                val outlineSize = Size((this.size.width - line).coerceAtLeast(0f), (this.size.height - line).coerceAtLeast(0f))
                drawRoundRect(frame, Offset(line / 2, line / 2), outlineSize, CornerRadius(outlineSize.height / 2),
                    style = Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))))
            }
            else -> Modifier.border(TagStyles.borderWidth, frame, CircleShape)
        })
        .then(if (onClick != null) Modifier.hoverable(source, enabled).clickable(source, indication = null,
            enabled = enabled, role = Role.Button) { onClick() } else Modifier)
        .then(if (disabled) Modifier.semantics { disabled() } else Modifier)
        .heightIn(min = size.height.dp).padding(horizontal = size.padding.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        content(ink)
        if (closable) TagClose(ink, disabled) { onClose?.invoke() }
    }
}

@Composable
private fun TagClose(ink: Color, disabled: Boolean, onClose: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val tint by animateColorAsState(if (hovered) Color(0x2E000000) else Color(0x14958F8F),
        islandAnimationSpec(IslandTransition.PassThroughHover), label = "Tag close hover")
    Box(Modifier.size(TagStyles.closeTarget).background(tint, CircleShape)
        .then(if (focused) Modifier.border(1.dp, TagStyles.focusColor, CircleShape) else Modifier)
        .hoverable(source, !disabled).clickable(source, indication = null, enabled = !disabled,
            role = Role.Button, onClick = onClose).semantics { contentDescription = "关闭标签" },
        contentAlignment = Alignment.Center) {
        BasicText("×", style = islandTokens.typography.style(size = TagStyles.closeFont).copy(color = ink))
    }
}

@Preview
@Composable
private fun TagPreview() { Tag("Animal Island", color = TagColor.AppTeal, closable = true) }
