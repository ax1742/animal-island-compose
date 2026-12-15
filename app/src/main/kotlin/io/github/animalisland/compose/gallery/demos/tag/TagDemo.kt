package io.github.animalisland.compose.gallery.demos.tag

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.TagColor
import io.github.animalisland.compose.tokens.TagSize
import io.github.animalisland.compose.tokens.TagVariant
import io.github.animalisland.compose.uikit.tag.Tag

@Composable
fun TagDemo() = DemoPage("Tag") {
    var size by rememberSaveable { mutableStateOf(TagSize.Medium) }
    var variant by rememberSaveable { mutableStateOf(TagVariant.Soft) }
    var color by rememberSaveable { mutableStateOf(TagColor.AppTeal) }
    var closable by rememberSaveable { mutableStateOf(true) }
    var enabled by rememberSaveable { mutableStateOf(true) }
    var visible by rememberSaveable { mutableStateOf(true) }
    var clicks by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Size 尺寸", TagSize.entries, size) { size = it }
    ChoiceRow("Variant 样式", TagVariant.entries, variant) { variant = it }
    ChoiceRow("Color 颜色", TagColor.entries, color) { color = it }
    GalleryChip("Enabled 启用", enabled) { enabled = !enabled }
    GalleryChip("Closable 可关闭", closable) { closable = !closable }
    if (visible) Tag("Island label 海岛标签", size = size, variant = variant, color = color, closable = closable,
        onClose = { visible = false }, onClick = { clicks++ }, disabled = !enabled)
    else GalleryChip("Restore 恢复") { visible = true }
    GalleryText("Body clicks 主体点击次数 $clicks")
}
