package io.github.animalisland.compose.gallery.demos.card

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.CardTone
import io.github.animalisland.compose.tokens.CardType
import io.github.animalisland.compose.uikit.card.Card
import io.github.animalisland.compose.uikit.card.CardText

@Composable
fun CardDemo() = DemoPage("Card") {
    var tone by rememberSaveable { mutableStateOf(CardTone.Default) }
    var type by rememberSaveable { mutableStateOf(CardType.Default) }
    var pattern by rememberSaveable { mutableStateOf(false) }
    var hover by rememberSaveable { mutableStateOf(false) }
    var clicks by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Surface 卡面", CardType.entries, type) { type = it }
    ChoiceRow("Color 颜色", CardTone.entries, tone) { tone = it }
    GalleryChip("Pattern 图案", pattern) { pattern = !pattern }
    GalleryChip("Hover effect 悬停效果", hover) { hover = !hover }
    Card(type = type, color = tone, pattern = tone.takeIf { pattern }, hoverable = hover, onClick = { clicks++ }) {
        CardText("A card with wrapping text to check clipping near both rounded edges. Click or use your keyboard to activate it.\n这段文字用于检查卡片圆角处的换行与裁切。可点击或用键盘触发。")
    }
    GalleryText("Activations 触发次数 $clicks")
}
