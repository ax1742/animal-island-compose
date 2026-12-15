package io.github.animalisland.compose.gallery.demos.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.uikit.time.Time
import io.github.animalisland.compose.uikit.time.TimeLocale
import io.github.animalisland.compose.uikit.time.TimeVariant

@Composable
fun TimeDemo() = DemoPage("Time") {
    var variant by rememberSaveable { mutableStateOf(TimeVariant.Default) }
    var locale by rememberSaveable { mutableStateOf(TimeLocale.En) }
    var format by rememberSaveable { mutableStateOf(false) }
    var fixed by rememberSaveable { mutableStateOf(false) }
    ChoiceRow("Variant 样式", TimeVariant.entries, variant) { variant = it }
    ChoiceRow("Locale 语言", TimeLocale.entries, locale) { locale = it }
    GalleryChip("Custom date 自定义日期格式", format) { format = !format }
    GalleryChip("Fixed sample 固定时间样例", fixed) { fixed = !fixed }
    Time(variant = variant, locale = locale, weekdayFormat = if (format) "ddd" else "dddd",
        dateFormat = if (format) "YYYY/MM/DD" else null, previewEpochMillis = 1_800_000_000_000L.takeIf { fixed })
}
