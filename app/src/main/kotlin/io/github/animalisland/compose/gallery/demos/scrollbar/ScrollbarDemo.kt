package io.github.animalisland.compose.gallery.demos.scrollbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import io.github.animalisland.compose.uikit.scrollbar.Scrollbar
import io.github.animalisland.compose.uikit.scrollbar.ScrollbarDirection

@Composable
fun ScrollbarDemo() = DemoPage("Scrollbar") {
    var direction by rememberSaveable { mutableStateOf(ScrollbarDirection.Vertical) }
    var thickness by rememberSaveable { mutableStateOf(8f) }
    var track by rememberSaveable { mutableStateOf(false) }
    ChoiceRow("Direction 方向", ScrollbarDirection.entries, direction) { direction = it }
    ChoiceRow("Thickness 粗细", listOf(8f, 12f, 0f, -4f, Float.NaN), thickness) { thickness = it }
    GalleryChip("Track 轨道", track) { track = !track }
    Scrollbar(
        Modifier.background(islandTokens.colors.primaryBackground),
        width = 260.dp, height = 210.dp, direction = direction, thumbSize = thickness.dp, showTrack = track,
    ) {
        Column(Modifier.width(420.dp).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(24) { GalleryText("Island row ${it + 1} · Scroll to see the remaining text\n岛屿列表第 ${it + 1} 行 · 滚动查看剩余内容") }
        }
    }
}
