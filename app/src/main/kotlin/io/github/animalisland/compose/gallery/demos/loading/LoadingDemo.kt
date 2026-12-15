package io.github.animalisland.compose.gallery.demos.loading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import io.github.animalisland.compose.uikit.loading.Loading
import io.github.animalisland.compose.uikit.loading.LoadingTip
import io.github.animalisland.compose.uikit.loading.LoadingType

@Composable
fun LoadingDemo() = DemoPage("Loading") {
    var mode by rememberSaveable { mutableStateOf(LoadingType.Snow) }
    var active by rememberSaveable { mutableStateOf(true) }
    var delay by rememberSaveable { mutableIntStateOf(0) }
    var fade by rememberSaveable { mutableIntStateOf(600) }
    var boat by rememberSaveable { mutableStateOf(true) }
    ChoiceRow("Scene 场景", LoadingType.entries, mode) { mode = it }
    ChoiceRow("Delay (ms) 延迟", listOf(0, 400, 1000), delay) { delay = it }
    ChoiceRow("Exit (ms) 退场时长", listOf(0, 600, 1000), fade) { fade = it }
    GalleryChip("Active 激活", active) { active = !active }
    GalleryChip("Boat 小船", boat) { boat = !boat }
    Box(Modifier.fillMaxWidth().height(280.dp).background(islandTokens.colors.primaryBackground), contentAlignment = Alignment.Center) {
        GalleryText("Underlying content 底层内容")
        Loading(type = mode, active = active, delayMillis = delay.toLong(), fadeDurationMillis = fade, showBoat = boat,
            tip = { LoadingTip("加载中 Loading") })
    }
}
