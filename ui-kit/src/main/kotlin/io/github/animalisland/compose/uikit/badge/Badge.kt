package io.github.animalisland.compose.uikit.badge

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.CardTone
import io.github.animalisland.compose.tokens.IslandCardStyles
import io.github.animalisland.compose.tokens.islandTokens

enum class BadgeSize { Small, Medium }

@Composable
fun Badge(
    modifier: Modifier = Modifier,
    count: Any? = null,
    overflowCount: Int = 99,
    showZero: Boolean = false,
    dot: Boolean = false,
    size: BadgeSize = BadgeSize.Medium,
    color: CardTone = CardTone.AppRed,
    title: String? = null,
    indicator: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val actual = when (count) {
        is Number -> count.toString()
        is String -> count.trim()
        else -> ""
    }
    val numeric = actual.toDoubleOrNull()
    val showAsDot = dot && numeric != 0.0
    val zero = numeric == 0.0
    val visible = showAsDot || indicator != null || actual.isNotEmpty() && (!zero || showZero)
    val shown = if (numeric != null && numeric > overflowCount) "$overflowCount+" else actual
    Box(modifier, contentAlignment = Alignment.TopEnd) {
        content?.invoke()
        if (visible) {
            BadgeIndicator(shown, title ?: actual.takeIf { it.isNotEmpty() && !showAsDot }, showAsDot,
                size, color, content != null, indicator)
        }
    }
}

private val fullWidthBadgeText = Regex("[\u2E80-\u9FFF\uF900-\uFAFF\uFF00-\uFFEF]")

@Composable
private fun BadgeIndicator(
    text: String, description: String?, dot: Boolean, badgeSize: BadgeSize, tone: CardTone,
    anchored: Boolean, content: (@Composable () -> Unit)?,
) {
    val progress = remember { Animatable(0f) }
    val spec = islandAnimationSpec<Float>(IslandTransition.Badge)
    LaunchedEffect(spec) { progress.animateTo(1f, spec) }
    val tokens = islandTokens
    val palette = IslandCardStyles.palette.getValue(tone)
    val diameter = if (dot) 10.dp else if (badgeSize == BadgeSize.Medium) 20.dp else 16.dp
    val circle = content == null && (text.length == 1 || text.length == 2 && !fullWidthBadgeText.containsMatchIn(text))
    val measure = if (dot || circle) Modifier.size(diameter) else Modifier.widthIn(min = diameter).heightIn(min = diameter)
    val shadow = tokens.shadows.small
    val decoration = if (anchored) Modifier.dropShadow(CircleShape,
        Shadow(shadow.blur, shadow.color, offset = DpOffset(shadow.offsetX, shadow.offsetY)))
        .border(2.dp, tokens.colors.background, CircleShape) else Modifier
    Box(measure.graphicsLayer {
        transformOrigin = TransformOrigin(1f, 0f)
        if (anchored) {
            translationX = this.size.width / 2
            translationY = -this.size.height / 2
        }
        alpha = progress.value
        scaleX = 0.6f + 0.4f * progress.value
        scaleY = scaleX
    }.then(decoration).background(palette.background, CircleShape).semantics {
        if (description != null) contentDescription = description
    }.then(if (dot || circle) Modifier else Modifier.padding(horizontal = if (badgeSize == BadgeSize.Small) 4.dp else 6.dp)),
        contentAlignment = Alignment.Center) {
        if (!dot) {
            if (content != null) content() else {
                val font = if (badgeSize == BadgeSize.Small) 9.sp else 10.sp
                BasicText(text, style = tokens.typography.style(font, FontWeight.Bold)
                    .copy(color = palette.foreground, lineHeight = font), maxLines = 1)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BadgePreview() {
    Badge(count = 102)
}
