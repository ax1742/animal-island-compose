package io.github.animalisland.compose.gallery.demos.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.image.Image
import io.github.animalisland.compose.uikit.image.ImageColor
import io.github.animalisland.compose.uikit.image.ImageVariant

@Composable
fun ImageDemo() = DemoPage("Image") {
    var variant by rememberSaveable { mutableStateOf(ImageVariant.Default) }
    var color by rememberSaveable { mutableStateOf(ImageColor.White) }
    var error by rememberSaveable { mutableStateOf(false) }
    var preview by rememberSaveable { mutableStateOf(true) }
    var lazy by rememberSaveable { mutableStateOf(false) }
    var loads by rememberSaveable { mutableIntStateOf(0) }
    var failures by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current
    ChoiceRow("Frame 相框", ImageVariant.entries, variant) { variant = it }
    ChoiceRow("Color 颜色", ImageColor.entries, color) { color = it }
    GalleryChip("Preview 预览", preview) { preview = !preview }
    GalleryChip("Broken source 损坏的图片地址", error) { error = !error }
    GalleryChip("Lazy 懒加载", lazy) { lazy = !lazy }
    val uri = if (error) "invalid://image" else "android.resource://${context.packageName}/${R.drawable.island_forest_grove}"
    Image(uri, alt = "Island forest 海岛森林", height = 160.dp, width = 240.dp, color = color, variant = variant,
        stampYear = "2026", lazy = lazy, preview = preview, onLoad = { loads++ }, onError = { failures++ })
    GalleryText("Loaded $loads · Errors $failures · 已加载 $loads · 失败 $failures")
}
