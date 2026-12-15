package io.github.animalisland.compose.gallery.demos.count_up

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.count_up.CountUp
import io.github.animalisland.compose.uikit.count_up.CountUpCelebrateOptions
import io.github.animalisland.compose.uikit.count_up.CountUpCompleteResult
import io.github.animalisland.compose.uikit.count_up.CountUpEasing
import io.github.animalisland.compose.uikit.count_up.CountUpVariant

@Composable
fun CountUpDemo() = DemoPage("CountUp") {
    var running by rememberSaveable { mutableStateOf(false) }
    var repeat by rememberSaveable { mutableStateOf(false) }
    var celebrate by rememberSaveable { mutableStateOf(true) }
    var complete by rememberSaveable { mutableIntStateOf(0) }
    var replay by rememberSaveable { mutableIntStateOf(0) }
    var seconds by rememberSaveable { mutableIntStateOf(2) }
    var ease by rememberSaveable { mutableStateOf(CountUpEasing.EaseOutCubic) }
    var variant by rememberSaveable { mutableStateOf(CountUpVariant.Island) }
    ChoiceRow("Seconds 秒数", listOf(0, 2, 5), seconds) { seconds = it }
    ChoiceRow("Easing 缓动曲线", CountUpEasing.entries, ease) { ease = it }
    ChoiceRow("Variant 样式", CountUpVariant.entries, variant) { variant = it }
    GalleryChip(if (running) "Pause 暂停" else "Start / Resume 开始或继续", running) { running = !running }
    GalleryChip("Restart 重启") { replay++; running = true }
    GalleryChip("Repeat 重复播放", repeat) { repeat = !repeat }
    GalleryChip("Celebrate 庆祝动效", celebrate) { celebrate = !celebrate }
    key(replay) {
        CountUp(12_345.95, start = -50.0, durationSeconds = seconds.toDouble(), isCounting = running, easing = ease.easing,
            thousandsSeparator = ",", variant = variant, bordered = true,
            celebrateOptions = if (celebrate) CountUpCelebrateOptions { GalleryText("Great! 太棒了！") } else null,
            suffix = { GalleryText("pts 分") }, onComplete = {
                complete++
                if (repeat) CountUpCompleteResult(true, 1.0, 1000.0) else null
            })
    }
    GalleryText("Completions 完成次数 $complete")
}
