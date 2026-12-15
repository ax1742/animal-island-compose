package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

object IslandUploadStyles {
    val cardSize = 84.dp
    val cardRadius = 16.dp
    val zoneRadius = 20.dp
    val rowRadius = 12.dp
    val borderStrong = Color(0xFFC4B89E)
    val border = Color(0xFFE8DCC8)
    val focus = Color(0xFFFFCC00)
    val cardMask = Color(0x8C0F0C08)

    fun surface(colors: IslandColors) = if (colors.background.luminance() < 0.5f) colors.backgroundSecondary else Color(0xFFFFFDF7)
    fun failure(colors: IslandColors) = if (colors.background.luminance() < 0.5f) colors.backgroundDisabled else Color(0xFFFDEEEE)
}
