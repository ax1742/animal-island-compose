package io.github.animalisland.compose.gallery.demos.carousel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.carousel.Carousel

@Composable
fun CarouselDemo() = DemoPage("Carousel") {
    var current by rememberSaveable { mutableIntStateOf(0) }
    var controlled by rememberSaveable { mutableStateOf(false) }
    var autoplay by rememberSaveable { mutableStateOf(false) }
    var loop by rememberSaveable { mutableStateOf(true) }
    var controls by rememberSaveable { mutableStateOf(true) }
    GalleryChip("Controlled 受控", controlled) { controlled = !controlled }
    GalleryChip("Autoplay 自动播放", autoplay) { autoplay = !autoplay }
    GalleryChip("Loop 循环", loop) { loop = !loop }
    GalleryChip("Arrows and dots 箭头与圆点", controls) { controls = !controls }
    if (controlled) ChoiceRow("Slide 轮播页", listOf(0, 1, 2), current) { current = it }
    val colors = listOf(Color(0xFFD6EAE4), Color(0xFFECDAB8), Color(0xFFE7DDF0))
    val slides: List<@Composable () -> Unit> = colors.mapIndexed { index, color ->
        { Box(Modifier.fillMaxWidth().height(230.dp).background(color), contentAlignment = Alignment.Center) {
            GalleryText(listOf("Island 岛屿", "Harbor 港口", "Starry camp 星空营地")[index], true)
        } }
    }
    Carousel(slides, activeIndex = current.takeIf { controlled }, autoplay = autoplay, loop = loop,
        showArrows = controls, showDots = controls, onChange = { current = it })
}
