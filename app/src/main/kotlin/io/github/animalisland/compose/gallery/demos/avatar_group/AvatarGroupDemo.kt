package io.github.animalisland.compose.gallery.demos.avatar_group

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.uikit.avatar.Avatar
import io.github.animalisland.compose.uikit.avatar.AvatarShape
import io.github.animalisland.compose.uikit.avatar.AvatarSize

@Composable
fun AvatarGroupDemo() = DemoPage("AvatarGroup") {
    var size by rememberSaveable { mutableStateOf(AvatarSize.Middle) }
    var shape by rememberSaveable { mutableStateOf(AvatarShape.Circle) }
    var max by rememberSaveable { mutableIntStateOf(3) }
    var gap by rememberSaveable { mutableIntStateOf(8) }
    ChoiceRow("Visible limit 最大可见数量", listOf(0, 1, 3, 6), max) { max = it }
    ChoiceRow("Overlap (dp) 重叠间距", listOf(0, 8, 16), gap) { gap = it }
    ChoiceRow("Shape 形状", AvatarShape.entries, shape) { shape = it }
    ChoiceRow("Size 尺寸", AvatarSize.entries, size) { size = it }
    val items: List<@Composable () -> Unit> = listOf(
        { Avatar(children = "岛", size = AvatarSize.Large) },
        { Avatar(children = "B") }, { Avatar(children = "C") },
        { Avatar(children = "D") }, { Avatar(children = "E") }, { Avatar(children = "F") },
    )
    Avatar.Group(items, maxCount = max, size = size, shape = shape, gap = gap.dp)
}
