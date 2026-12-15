package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BackgroundType {
    Grid, Sprinkles, SweetCorner, CoffeeBreak, Default, DotsDarkGreen, DotsPink, DotsPurple, DotsBlue, DotsYellow, DotsOrange, DotsTeal, DotsGreen, DotsRed, DotsLimeGreen, DotsYellowGreen, DotsBrown, DotsWarmPeachPink, DotsGray,
}

data class DotColors(val base: Color, val large: Color, val small: Color)

object IslandBackgroundStyles {
    val dots = mapOf(
        BackgroundType.Default to DotColors(Color(0xFFF7F3DF), Color(0xFFC4B89E).copy(alpha = 0.15f), Color(0xFFC4B89E).copy(alpha = 0.1f)),
        BackgroundType.DotsDarkGreen to DotColors(Color(0xFFBFE3BF), Color(0xFF5AA05A).copy(alpha = 0.22f), Color(0xFF8CC88C).copy(alpha = 0.15f)),
        BackgroundType.DotsPink to DotColors(Color(0xFFFDE4E8), Color(0xFFF8A6B2).copy(alpha = 0.26f), Color(0xFFFFC8D2).copy(alpha = 0.18f)),
        BackgroundType.DotsPurple to DotColors(Color(0xFFF0E8FF), Color(0xFFB77DEE).copy(alpha = 0.18f), Color(0xFFDCB4FF).copy(alpha = 0.12f)),
        BackgroundType.DotsBlue to DotColors(Color(0xFFE8EDFF), Color(0xFF889DF0).copy(alpha = 0.18f), Color(0xFFB4C3FF).copy(alpha = 0.12f)),
        BackgroundType.DotsYellow to DotColors(Color(0xFFFFF8E0), Color(0xFFF7CD67).copy(alpha = 0.26f), Color(0xFFFFE6A0).copy(alpha = 0.18f)),
        BackgroundType.DotsOrange to DotColors(Color(0xFFFFF0E8), Color(0xFFE59266).copy(alpha = 0.18f), Color(0xFFFFBE96).copy(alpha = 0.12f)),
        BackgroundType.DotsTeal to DotColors(Color(0xFFE8FAF5), Color(0xFF82D5BB).copy(alpha = 0.26f), Color(0xFFAAEBD2).copy(alpha = 0.18f)),
        BackgroundType.DotsGreen to DotColors(Color(0xFFE8F5E8), Color(0xFF8AC68A).copy(alpha = 0.18f), Color(0xFFB4DCB4).copy(alpha = 0.12f)),
        BackgroundType.DotsRed to DotColors(Color(0xFFFFE8E8), Color(0xFFFC736D).copy(alpha = 0.18f), Color(0xFFFFA09B).copy(alpha = 0.12f)),
        BackgroundType.DotsLimeGreen to DotColors(Color(0xFFF5F8E0), Color(0xFFD1DA49).copy(alpha = 0.26f), Color(0xFFE6F082).copy(alpha = 0.18f)),
        BackgroundType.DotsYellowGreen to DotColors(Color(0xFFFFFDE8), Color(0xFFECDF52).copy(alpha = 0.26f), Color(0xFFFFF58C).copy(alpha = 0.18f)),
        BackgroundType.DotsBrown to DotColors(Color(0xFFF5F0E0), Color(0xFF9A835A).copy(alpha = 0.18f), Color(0xFFBEA578).copy(alpha = 0.12f)),
        BackgroundType.DotsWarmPeachPink to DotColors(Color(0xFFFFF0E8), Color(0xFFE18C6F).copy(alpha = 0.18f), Color(0xFFFFB9A0).copy(alpha = 0.12f)),
        BackgroundType.DotsGray to DotColors(Color(0xFFFFFFFF), Color(0xFF8C8C8C).copy(alpha = 0.18f), Color(0xFFBEBEBE).copy(alpha = 0.12f)),
    )
    val gridBase = Color(0xFFF7F3DF)
    val gridLine = Color(0xFFC4B89E)
    val sceneBase = Color(0xFFFDF3E3)
    val gridStep = 24.dp
    val largeStep = 28.dp
    val smallStep = 14.dp
    val smallOffset = 7.dp
    val largeRadius = 1.4.dp
    val smallRadius = 1.dp
}
