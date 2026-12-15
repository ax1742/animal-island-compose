package io.github.animalisland.compose.gallery.demos.avatar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.avatar.Avatar
import io.github.animalisland.compose.uikit.avatar.AvatarShape
import io.github.animalisland.compose.uikit.avatar.AvatarSize

@Composable
fun AvatarDemo() = DemoPage("Avatar") {
    var shape by rememberSaveable { mutableStateOf(AvatarShape.Circle) }
    var size by rememberSaveable { mutableStateOf(AvatarSize.Middle) }
    var state by rememberSaveable { mutableStateOf("Text") }
    var errors by rememberSaveable { mutableIntStateOf(0) }
    var custom by rememberSaveable { mutableStateOf(false) }
    var fallback by rememberSaveable { mutableStateOf(true) }
    ChoiceRow("Shape 形状", AvatarShape.entries, shape) { shape = it }
    ChoiceRow("Size 尺寸", AvatarSize.entries, size) { size = it }
    ChoiceRow("Content 内容", listOf("Text", "Icon", "Image", "Error"), state) { state = it }
    GalleryChip("Custom 68 dp 自定义尺寸", custom) { custom = !custom }
    GalleryChip("Fallback 使用回退内容", fallback) { fallback = !fallback }
    Avatar(shape = shape, size = size, customSize = 68.dp.takeIf { custom },
        src = "unknown://missing".takeIf { state == "Error" },
        painter = if (state == "Image") painterResource(R.drawable.island_back_top_rocket) else null,
        alt = "Island avatar 岛屿头像",
        children = when (state) { "Text" -> "Island 岛屿"; "Error" -> "AI"; else -> null },
        onError = { errors++; fallback })
    GalleryText("Image errors 图片加载错误次数 $errors")
}
