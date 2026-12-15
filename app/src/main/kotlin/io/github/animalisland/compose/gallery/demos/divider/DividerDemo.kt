package io.github.animalisland.compose.gallery.demos.divider

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.gallery.galleryChoiceLabel
import io.github.animalisland.compose.tokens.DividerType
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.divider.Divider

@Composable
fun DividerDemo() = DemoPage("Divider") {
    var animated by rememberSaveable { mutableStateOf(true) }
    var narrow by rememberSaveable { mutableStateOf(false) }
    var iconSize by rememberSaveable { mutableStateOf(24) }
    var iconGap by rememberSaveable { mutableStateOf(8) }
    GalleryChip("Play ocean wave 播放海浪", animated) { animated = !animated }
    GalleryChip("Narrow container 窄容器", narrow) { narrow = !narrow }
    ChoiceRow("Icon size 图标大小", listOf(18, 24, 32), iconSize) { iconSize = it }
    ChoiceRow("Icon gap 图标间距", listOf(4, 8, 16), iconGap) { iconGap = it }
    Column(if (narrow) Modifier.widthIn(max = 175.dp) else Modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        DividerType.entries.forEach {
            GalleryText(galleryChoiceLabel(it))
            Divider(type = it, animated = animated)
        }
        GalleryText("Repeated icon 重复图标")
        Divider(icon = { Image(painterResource(R.drawable.island_fish), null) }, iconSize = iconSize.dp, iconGap = iconGap.dp)
    }
}
