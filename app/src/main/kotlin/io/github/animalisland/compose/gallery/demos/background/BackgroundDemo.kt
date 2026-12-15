package io.github.animalisland.compose.gallery.demos.background

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import io.github.animalisland.compose.tokens.BackgroundType
import io.github.animalisland.compose.uikit.background.Background

@Composable
fun BackgroundDemo() = DemoPage("Background") {
    var type by rememberSaveable { mutableStateOf(BackgroundType.Default) }
    var narrow by rememberSaveable { mutableStateOf(false) }
    ChoiceRow("Pattern 图案", BackgroundType.entries, type) { type = it }
    GalleryChip("Narrow container 窄容器", narrow) { narrow = !narrow }
    Box(if (narrow) Modifier.widthIn(max = 160.dp) else Modifier) {
        Background(Modifier.height(220.dp), type) {
            Box(Modifier.padding(20.dp)) { GalleryText("Content draws above the wallpaper 内容位于壁纸上方") }
        }
    }
}
