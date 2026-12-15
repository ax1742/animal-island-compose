package io.github.animalisland.compose.gallery.demos.skeleton_avatar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.skeleton_avatar.SkeletonAvatar
import io.github.animalisland.compose.uikit.skeleton_avatar.SkeletonAvatarShape

@Composable
fun SkeletonAvatarDemo() = DemoPage("SkeletonAvatar") {
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var active by rememberSaveable { mutableStateOf(true) }
    var shape by rememberSaveable { mutableStateOf(SkeletonAvatarShape.Circle) }
    ChoiceRow("Shape 形状", SkeletonAvatarShape.entries, shape) { shape = it }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    GalleryChip("Shimmer 微光动效", active) { active = !active }
    SkeletonAvatar(size = size, active = active, shape = shape)
}
