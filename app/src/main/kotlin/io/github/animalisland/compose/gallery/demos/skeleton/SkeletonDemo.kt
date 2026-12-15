package io.github.animalisland.compose.gallery.demos.skeleton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.skeleton.Skeleton
import io.github.animalisland.compose.uikit.skeleton.SkeletonVariant
import io.github.animalisland.compose.uikit.skeleton.SkeletonWidth

@Composable
fun SkeletonDemo() = DemoPage("Skeleton") {
    var variant by rememberSaveable { mutableStateOf(SkeletonVariant.Paragraph) }
    var active by rememberSaveable { mutableStateOf(true) }
    var loading by rememberSaveable { mutableStateOf(true) }
    var rows by rememberSaveable { mutableIntStateOf(3) }
    ChoiceRow("Shape 形状", SkeletonVariant.entries, variant) { variant = it }
    ChoiceRow("Rows 行数", listOf(1, 3, 5), rows) { rows = it }
    GalleryChip("Shimmer 微光动效", active) { active = !active }
    GalleryChip("Loading 加载中", loading) { loading = !loading }
    Skeleton(loading = loading, active = active, variant = variant, rows = rows,
        rowWidths = listOf(SkeletonWidth.Fraction(1f), SkeletonWidth.Fraction(0.78f), SkeletonWidth.Fixed(128.dp))) {
        GalleryText("Content is ready 内容已就绪")
    }
}
