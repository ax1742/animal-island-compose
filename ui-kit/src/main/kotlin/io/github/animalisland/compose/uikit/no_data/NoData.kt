package io.github.animalisland.compose.uikit.no_data

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R

enum class NoDataVariant { Default, Search, Simple }

@Composable
fun NoData(
    modifier: Modifier = Modifier,
    variant: NoDataVariant = NoDataVariant.Default,
    size: IslandSize = IslandSize.Middle,
    title: String? = if (variant == NoDataVariant.Search) "没有找到相关结果" else "暂无数据",
    description: String? = null,
    icon: (@Composable () -> Unit)? = null,
    showIcon: Boolean = true,
    extra: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
    bordered: Boolean = false,
) {
    val tokens = islandTokens
    val border = if (!bordered) Modifier else Modifier.background(tokens.colors.background, RoundedCornerShape(20.dp))
        .drawWithContent {
            drawContent()
            val stroke = 1.5.dp.toPx().coerceAtMost(this.size.minDimension)
            if (stroke > 0f) {
                drawRoundRect(tokens.colors.borderLight, Offset(stroke / 2, stroke / 2),
                    Size(this.size.width - stroke, this.size.height - stroke), CornerRadius(20.dp.toPx()),
                    style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
            }
        }
    val (art, symbol, spacing) = when (size) {
        IslandSize.Small -> Triple(64.dp, 32.dp, 14.dp)
        IslandSize.Middle -> Triple(96.dp, 52.dp, 22.dp)
        IslandSize.Large -> Triple(120.dp, 64.dp, 26.dp)
    }
    val vertical = when (size) {
        IslandSize.Small -> 18.dp
        IslandSize.Middle -> 32.dp
        IslandSize.Large -> 40.dp
    }
    val heading = when (size) {
        IslandSize.Small -> 14.sp
        IslandSize.Middle -> 16.sp
        IslandSize.Large -> 18.sp
    }
    Column(modifier.fillMaxWidth().then(border).padding(horizontal = if (size == IslandSize.Small) 12.dp else 24.dp,
        vertical = vertical), horizontalAlignment = Alignment.CenterHorizontally) {
        if (showIcon) {
            Box(Modifier.size(if (variant == NoDataVariant.Simple || icon != null) symbol else art)
                .clearAndSetSemantics { hideFromAccessibility() }, contentAlignment = Alignment.Center) {
                if (icon != null) icon() else Image(painterResource(
                    if (variant == NoDataVariant.Search) R.drawable.island_search else R.drawable.island_no_data), null)
            }
            Spacer(Modifier.height(if (variant == NoDataVariant.Simple && size == IslandSize.Middle) 16.dp else spacing))
        }
        if (title != null) BasicText(title, style = tokens.typography.style(heading, FontWeight.Bold)
            .copy(color = tokens.colors.text, textAlign = TextAlign.Center, lineHeight = heading * 1.5f))
        if (description != null) {
            val font = when (size) {
                IslandSize.Small -> 12.sp
                IslandSize.Middle -> 13.sp
                IslandSize.Large -> 14.sp
            }
            BasicText(description, Modifier.widthIn(max = 260.dp).padding(top = if (size == IslandSize.Small) 5.dp else 8.dp),
                style = tokens.typography.style(font).copy(color = tokens.colors.textSecondary, textAlign = TextAlign.Center, lineHeight = font * 1.8f))
        }
        val actions = extra ?: content
        if (actions != null) FlowRow(Modifier.padding(top = if (size == IslandSize.Small) 14.dp else 22.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) { actions() }
    }
}

@Preview(showBackground = true)
@Composable
fun NoDataPreview() {
    NoData(bordered = true, description = "Choose another topic.")
}
