package io.github.animalisland.compose.gallery.demos.skeleton_button

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.skeleton_button.SkeletonButton

@Composable
fun SkeletonButtonDemo() = DemoPage("SkeletonButton") {
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var active by rememberSaveable { mutableStateOf(true) }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    GalleryChip("Shimmer 微光动效", active) { active = !active }
    SkeletonButton(size = size, active = active)
}
