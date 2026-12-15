package io.github.animalisland.compose.gallery.demos.countdown

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.countdown.Countdown
import io.github.animalisland.compose.uikit.countdown.CountdownShakeOptions
import io.github.animalisland.compose.uikit.countdown.CountdownVariant

@Composable
fun CountdownDemo() = DemoPage("Countdown") {
    var deadline by rememberSaveable { mutableLongStateOf(System.currentTimeMillis() + 15_000L) }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var variant by rememberSaveable { mutableStateOf(CountdownVariant.Island) }
    var pattern by rememberSaveable { mutableStateOf("mm:ss") }
    var shake by rememberSaveable { mutableStateOf(true) }
    var border by rememberSaveable { mutableStateOf(true) }
    var finishes by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    ChoiceRow("Variant 样式", CountdownVariant.entries, variant) { variant = it }
    ChoiceRow("Format 格式", listOf("mm:ss", "HH:mm:ss", "DD 天 HH:mm:ss"), pattern) { pattern = it }
    GalleryChip("Shake 抖动", shake) { shake = !shake }
    GalleryChip("Digit border 数字边框", border) { border = !border }
    GalleryChip("Restart at 12 seconds 从 12 秒重启") { deadline = System.currentTimeMillis() + 12_000L }
    GalleryChip("Restart at 5 seconds 从 5 秒重启") { deadline = System.currentTimeMillis() + 5_000L }
    Countdown(deadline, format = pattern, size = size, variant = variant, bordered = border, reminder = true,
        shake = CountdownShakeOptions().takeIf { shake }, onFinish = { finishes++ })
    GalleryText("Finishes 结束次数 $finishes")
}
