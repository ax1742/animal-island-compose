package io.github.animalisland.compose.gallery.demos.typewriter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.typewriter.Typewriter

@Composable
fun TypewriterDemo() = DemoPage("Typewriter") {
    var auto by rememberSaveable { mutableStateOf(true) }
    var speed by rememberSaveable { mutableIntStateOf(90) }
    var sample by rememberSaveable { mutableStateOf("Mixed") }
    var triggers by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableIntStateOf(0) }
    GalleryChip("Autoplay 自动播放", auto) { auto = !auto }
    GalleryChip("Replay text 重播文字") { triggers++ }
    ChoiceRow("Text 文本", listOf("Mixed", "Short"), sample) { sample = it }
    ChoiceRow("Character interval (ms) 逐字间隔", listOf(45, 90, 160), speed) { speed = it }
    val tokens = islandTokens
    val text = buildAnnotatedString {
        if (sample == "Mixed") {
            append("动物岛 · Hello 👩🏽‍🚀\n")
            withStyle(SpanStyle(color = tokens.colors.primary.normal, fontWeight = FontWeight.Bold)) {
                append("Rich text 富文本")
            }
            append(" · 第二行")
        } else append("Hello! 你好！")
    }
    Typewriter(text, speedMs = speed, trigger = triggers, autoPlay = auto,
        style = tokens.typography.style(tokens.typography.largeSize).copy(color = tokens.colors.text),
        onDone = { completed++ })
    GalleryText("Completed 完成次数 $completed")
}
