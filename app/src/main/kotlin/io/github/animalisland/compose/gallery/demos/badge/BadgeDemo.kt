package io.github.animalisland.compose.gallery.demos.badge

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.tokens.CardTone
import io.github.animalisland.compose.uikit.badge.Badge
import io.github.animalisland.compose.uikit.badge.BadgeSize
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonText

@Composable
fun BadgeDemo() = DemoPage("Badge") {
    var count by rememberSaveable { mutableStateOf("1") }
    var color by rememberSaveable { mutableStateOf(CardTone.AppRed) }
    var size by rememberSaveable { mutableStateOf(BadgeSize.Medium) }
    var dot by rememberSaveable { mutableStateOf(false) }
    var showZero by rememberSaveable { mutableStateOf(false) }
    var anchor by rememberSaveable { mutableStateOf(true) }
    ChoiceRow("Count 数量", listOf("", "0", "1", "99", "100", "热更"), count) { count = it }
    ChoiceRow("Size 尺寸", BadgeSize.entries, size) { size = it }
    ChoiceRow("Color 颜色", CardTone.entries.filter { it != CardTone.Default }, color) { color = it }
    GalleryChip("Dot 圆点", dot) { dot = !dot }
    GalleryChip("Show zero 显示零值", showZero) { showZero = !showZero }
    GalleryChip("Show anchor 显示锚点", anchor) { anchor = !anchor }
    val content: (@Composable () -> Unit)? = if (anchor) ({ Button(onClick = {}) { ButtonText("Updates 更新") } }) else null
    Badge(Modifier.padding(16.dp), count = count, showZero = showZero, dot = dot, size = size,
        color = color, title = "Updates $count 次更新", content = content)
}
