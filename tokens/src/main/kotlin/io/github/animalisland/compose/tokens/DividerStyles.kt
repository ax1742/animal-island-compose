package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class DividerType { DashedBrown, Thin, Hairline, WaveYellow, Squiggle, OceanWave }

object IslandDividerStyles {
    val brown = Color(0xFFC4B89E)
    val thin = Color(0xFFE8DEC7)
    val hair = Color(0xFFD5C3A2)
    val yellow = Color(0xFFF5D04A)
    val teal = Color(0xFF19C8B9)
    val iconSize = 24.dp
    val iconGap = 8.dp
    val iconAreaMin = 20.dp
    val linkWidth = 4.dp
    val linkHeight = 2.dp
    val dashTile = 12.dp
    val hairTile = 6.dp
    val yellowTile = 40.dp
    val squiggleTile = 120.dp
    val waveTile = 128.dp
    val oceanHeight = 24.dp

    fun height(type: DividerType) = when (type) {
        DividerType.Thin, DividerType.Hairline -> 1.dp
        DividerType.DashedBrown -> 12.dp
        DividerType.WaveYellow -> 14.dp
        DividerType.Squiggle -> 10.dp
        DividerType.OceanWave -> oceanHeight
    }
}
