package io.github.animalisland.compose.gallery.demos.title

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.galleryChoiceLabel
import io.github.animalisland.compose.tokens.CardTone
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.TitleVariant
import io.github.animalisland.compose.uikit.title.Title
import io.github.animalisland.compose.uikit.title.TitleText

@Composable
fun TitleDemo() = DemoPage("Title") {
    var tone by rememberSaveable { mutableStateOf(CardTone.Default) }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    ChoiceRow("Color 颜色", CardTone.entries, tone) { tone = it }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    TitleVariant.entries.forEach {
        Title(size = size, color = tone, variant = it) { TitleText("Animal Island 动物岛 · ${galleryChoiceLabel(it)}") }
    }
}
