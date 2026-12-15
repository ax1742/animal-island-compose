package io.github.animalisland.compose.gallery.demos.back_top

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.back_top.BackTop
import kotlinx.coroutines.launch

@Composable
fun BackTopDemo() = DemoPage("BackTop") {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var threshold by rememberSaveable { mutableIntStateOf(400) }
    var duration by rememberSaveable { mutableIntStateOf(300) }
    var clicks by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Threshold (dp) 显示阈值", listOf(0, 100, 400), threshold) { threshold = it }
    ChoiceRow("Duration (ms) 时长", listOf(0, 300, 800), duration) { duration = it }
    GalleryChip("Jump to end 跳到末尾") { scope.launch { scroll.scrollTo(scroll.maxValue) } }
    GalleryText("Scroll ${scroll.value} px · $clicks activations · 已滚动 ${scroll.value} px · 触发 $clicks 次")
    Box(Modifier.height(360.dp).fillMaxWidth().background(islandTokens.colors.backgroundSecondary)) {
        Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            repeat(40) { GalleryText("Island route 海岛路线 ${it + 1}") }
        }
        BackTop(scroll, Modifier.align(Alignment.BottomEnd), threshold.dp, { clicks++ }, duration)
    }
}
