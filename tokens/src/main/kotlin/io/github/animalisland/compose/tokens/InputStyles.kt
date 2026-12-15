package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class InputStatus { Normal, Warning, Error }

object IslandInputStyles {
    val fill = Color(0xFFFFFDF7)
    val disabledFill = Color(0xFFECE8DC)
    val text = Color(0xFF794F3F)
    val hint = Color(0xFFC4B89E)
    val shade = Color(0xFFD4C9B4)
    val shadeHover = Color(0xFFC4B89E)
    val actionHighlight = Color(0xFF725D42)
    val accessoryGap = 6.dp
    val clearGap = 4.dp

    fun shadowDepth(size: IslandSize) = when (size) {
        IslandSize.Small -> 2.dp
        IslandSize.Middle -> 3.dp
        IslandSize.Large -> 4.dp
    }
}
