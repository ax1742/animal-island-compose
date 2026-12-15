package io.github.animalisland.compose.gallery.demos.collapse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonText
import io.github.animalisland.compose.uikit.collapse.Collapse

@Composable
fun CollapseDemo() = DemoPage("Collapse") {
    var disabled by rememberSaveable { mutableStateOf(false) }
    var long by rememberSaveable { mutableStateOf(false) }
    GalleryChip("Disable toggle 禁用切换", disabled) { disabled = !disabled }
    GalleryChip("Grow answer 增加回答内容", long) { long = !long }
    Collapse(question = { GalleryText("Can the height change during animation? 动效过程中可以改变高度吗？") }, defaultExpanded = false,
        disabled = disabled, answer = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GalleryText(if (long) "Open and close again while the answer is still moving. The height comes from measured content. \n在回答内容移动时再次展开或收起。高度由内容实测决定。".repeat(6)
                else "The answer follows its measured height. 回答区域会随内容实测高度变化。")
                Button(onClick = { long = !long }) { ButtonText("Change answer size 改变回答高度") }
            }
        })
    Collapse(question = { GalleryText("Initially expanded 默认展开") }, defaultExpanded = true, answer = { GalleryText("Visible immediately. 内容立即可见。") })
}
