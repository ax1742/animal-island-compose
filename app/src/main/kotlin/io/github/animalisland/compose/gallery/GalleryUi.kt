package io.github.animalisland.compose.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.tokens.islandTokens

internal data class GalleryDemo(val id: String, val route: String, val title: String, val content: @Composable () -> Unit)

internal class GallerySettings(val motion: MutableState<String>, val dark: MutableState<Boolean>)

internal val LocalGallerySettings = staticCompositionLocalOf<GallerySettings> {
    error("Gallery settings must be provided by the activity.")
}

@Composable
internal fun DemoPage(title: String, content: @Composable ColumnScope.() -> Unit) {
    val settings = LocalGallerySettings.current
    var replay by rememberSaveable { mutableIntStateOf(0) }
    Column(
        Modifier.fillMaxWidth().background(islandTokens.colors.background).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GalleryText(galleryComponentTitle(title), true)
        ChoiceRow("Motion 动画", listOf("Normal", "Slow", "Off"), settings.motion.value) { settings.motion.value = it }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GalleryChip(if (settings.dark.value) "Light theme 浅色主题" else "Dark theme 深色主题") {
                settings.dark.value = !settings.dark.value
            }
            GalleryChip("Replay 重播") { replay += 1 }
        }
        key(replay) { content() }
    }
}

@Composable
internal fun GalleryText(text: String, heading: Boolean = false) {
    val tokens = islandTokens
    BasicText(
        text,
        modifier = if (heading) Modifier.semantics { heading() } else Modifier,
        style = tokens.typography.style(
            size = if (heading) tokens.typography.largeSize * 1.5f else tokens.typography.baseSize,
            weight = if (heading) FontWeight.Bold else FontWeight.Normal,
        ).copy(color = tokens.colors.text),
    )
}

@Composable
internal fun <T> ChoiceRow(title: String, choices: List<T>, selected: T, onSelect: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        GalleryText(title)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEach { choice -> GalleryChip(galleryChoiceLabel(choice), selected == choice) { onSelect(choice) } }
        }
    }
}

@Composable
internal fun GalleryChip(text: String, isSelected: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val tokens = islandTokens
    val shape = RoundedCornerShape(tokens.borders.radiusSmall)
    BasicText(
        text,
        modifier = modifier.islandAction(
            shape = shape,
            background = if (isSelected) tokens.colors.primaryBackground else tokens.colors.backgroundSecondary,
            onClick = onClick,
        )
            .semantics { selected = isSelected }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        style = tokens.typography.style().copy(color = tokens.colors.text),
    )
}
