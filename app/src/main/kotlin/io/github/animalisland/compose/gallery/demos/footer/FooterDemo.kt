package io.github.animalisland.compose.gallery.demos.footer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.uikit.footer.Footer

@Composable
fun FooterDemo() = DemoPage("Footer") {
    var custom by rememberSaveable { mutableStateOf(false) }
    var narrow by rememberSaveable { mutableStateOf(false) }
    GalleryChip("Custom notice 自定义页脚", custom) { custom = !custom }
    GalleryChip("Narrow container 窄容器", narrow) { narrow = !narrow }
    Box(if (narrow) Modifier.widthIn(max = 155.dp) else Modifier) {
        if (custom) Footer(text = "Animal Island · This notice wraps on narrow screens. 动物岛 · 此公告可在窄屏中换行。", year = 2024)
        else Footer()
    }
}
