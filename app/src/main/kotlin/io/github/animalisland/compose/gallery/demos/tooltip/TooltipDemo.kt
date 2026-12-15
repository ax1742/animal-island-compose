package io.github.animalisland.compose.gallery.demos.tooltip

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.tooltip.Tooltip
import io.github.animalisland.compose.uikit.tooltip.TooltipPlacement
import io.github.animalisland.compose.uikit.tooltip.TooltipTrigger
import io.github.animalisland.compose.uikit.tooltip.TooltipVariant

@Composable
fun TooltipDemo() = DemoPage("Tooltip") {
    var placement by rememberSaveable { mutableStateOf(TooltipPlacement.Top) }
    var trigger by rememberSaveable { mutableStateOf(TooltipTrigger.Click) }
    var variant by rememberSaveable { mutableStateOf(TooltipVariant.Default) }
    var bordered by rememberSaveable { mutableStateOf(true) }
    var multiline by rememberSaveable { mutableStateOf(false) }
    ChoiceRow("Placement 方位", TooltipPlacement.entries, placement) { placement = it }
    ChoiceRow("Trigger 触发方式", TooltipTrigger.entries, trigger) { trigger = it }
    ChoiceRow("Variant 样式", TooltipVariant.entries, variant) { variant = it }
    GalleryChip("Border 边框", bordered) { bordered = !bordered }
    GalleryChip("Multi-line text 多行文字", multiline) { multiline = !multiline }
    val tokens = islandTokens
    Box(Modifier.fillMaxWidth().height(230.dp), contentAlignment = Alignment.Center) {
        Tooltip(if (multiline) "欢迎来到动物岛。\n这一段提示用于验证窄屏中文换行。\nWelcome to Animal Island. This tip tests wrapping on narrow screens." else "Island tip 海岛提示",
            placement = placement, trigger = trigger, variant = variant, bordered = bordered) { modifier, click ->
            BasicText("Anchor 锚点", modifier.islandAction(RoundedCornerShape(20.dp), tokens.colors.primaryBackground, onClick = click).padding(16.dp),
                style = tokens.typography.style().copy(color = tokens.colors.text))
        }
    }
}
