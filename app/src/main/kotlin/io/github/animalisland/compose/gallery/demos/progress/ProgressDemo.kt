package io.github.animalisland.compose.gallery.demos.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.progress.Progress
import io.github.animalisland.compose.uikit.progress.ProgressVariant

@Composable
fun ProgressDemo() = DemoPage("Progress") {
    var value by rememberSaveable { mutableIntStateOf(30) }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var scene by rememberSaveable { mutableStateOf<ProgressVariant?>(null) }
    var duration by rememberSaveable { mutableIntStateOf(600) }
    var wave by rememberSaveable { mutableStateOf(false) }
    var color by rememberSaveable { mutableStateOf(false) }
    var formatted by rememberSaveable { mutableStateOf(false) }
    ChoiceRow("Value 值", listOf(0, 25, 30, 73, 100), value) { value = it }
    ChoiceRow("Height 高度", IslandSize.entries, size) { size = it }
    ChoiceRow("Scene 场景", listOf(null) + ProgressVariant.entries, scene) { scene = it }
    ChoiceRow("Duration (ms) 时长", listOf(0, 250, 600, 1000), duration) { duration = it }
    GalleryChip("Wave 波浪", wave) { wave = !wave }
    GalleryChip("Custom color 自定义颜色", color) { color = !color }
    GalleryChip("Custom label 自定义文案", formatted) { formatted = !formatted }
    val info: (@Composable (Float) -> Unit)? = if (formatted) ({ GalleryText("${it.toInt()} / 100") }) else null
    Progress(value.toFloat(), size = size, variant = scene, wave = wave, durationMillis = duration,
        color = if (color) Color(0xFF889DF0) else null, infoFormat = info)
}
