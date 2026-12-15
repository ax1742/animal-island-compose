package io.github.animalisland.compose.gallery.demos.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.drawer.Drawer
import io.github.animalisland.compose.uikit.drawer.DrawerPlacement

@Composable
fun DrawerDemo() = DemoPage("Drawer") {
    var open by rememberSaveable { mutableStateOf(false) }
    var placement by rememberSaveable { mutableStateOf(DrawerPlacement.Right) }
    var mask by rememberSaveable { mutableStateOf(true) }
    var push by rememberSaveable { mutableStateOf(true) }
    ChoiceRow("Placement 方位", DrawerPlacement.entries, placement) { placement = it }
    GalleryChip("Mask closes 点击遮罩关闭", mask) { mask = !mask }
    GalleryChip("Push background 背景景深", push) { push = !push }
    GalleryChip("Open drawer 打开抽屉") { open = true }
    Drawer(open, placement = placement, maskClosable = mask, pushBackground = push, onClose = { open = false },
        title = { GalleryText("Island drawer 海岛抽屉", true) }, footer = { GalleryChip("Close drawer 关闭抽屉") { open = false } },
        background = { Column(Modifier.fillMaxWidth().background(islandTokens.colors.backgroundSecondary).padding(24.dp)) {
            GalleryText("Island page 海岛页面", true)
            GalleryText("Open the drawer to see the page depth change. 打开抽屉，查看背景的景深变化。")
        } }) {
        repeat(18) { GalleryText("Section 章节 ${it + 1}") }
    }
}
