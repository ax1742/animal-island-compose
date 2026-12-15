package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class CardTone { Default, AppPink, Purple, AppBlue, AppYellow, AppOrange, AppTeal, AppGreen, AppRed, LimeGreen, YellowGreen, Brown, WarmPeachPink }
enum class CardType { Default, Dashed }
data class CardPalette(val background: Color, val foreground: Color)

object IslandCardStyles {
    val radius = 20.dp
    val horizontal = 24.dp
    val vertical = 16.dp
    val hoverOffset = (-2).dp
    val dashedBase = Color(0xFFFAF8F2)
    val dashedBorder = Color(0xFFE8DCC8)
    val dashedHoverBorder = Color(0xFFD4C4A8)
    val palette = mapOf(
        CardTone.Default to CardPalette(Color(0xFFF7F3DF), Color(0xFF725D42)),
        CardTone.AppPink to CardPalette(Color(0xFFF8A6B2), Color(0xFFFFFFFF)),
        CardTone.Purple to CardPalette(Color(0xFFB77DEE), Color(0xFFFFFFFF)),
        CardTone.AppBlue to CardPalette(Color(0xFF889DF0), Color(0xFFFFFFFF)),
        CardTone.AppYellow to CardPalette(Color(0xFFF7CD67), Color(0xFF725D42)),
        CardTone.AppOrange to CardPalette(Color(0xFFE59266), Color(0xFFFFFFFF)),
        CardTone.AppTeal to CardPalette(Color(0xFF82D5BB), Color(0xFFFFFFFF)),
        CardTone.AppGreen to CardPalette(Color(0xFF8AC68A), Color(0xFFFFFFFF)),
        CardTone.AppRed to CardPalette(Color(0xFFFC736D), Color(0xFFFFFFFF)),
        CardTone.LimeGreen to CardPalette(Color(0xFFD1DA49), Color(0xFF3D5A1A)),
        CardTone.YellowGreen to CardPalette(Color(0xFFECDF52), Color(0xFF725D42)),
        CardTone.Brown to CardPalette(Color(0xFF9A835A), Color(0xFFFFFFFF)),
        CardTone.WarmPeachPink to CardPalette(Color(0xFFE18C6F), Color(0xFFFFFFFF)),
    )
    val pattern = mapOf(
        CardTone.Default to DotColors(Color(0xFFF7F3DF), Color(0xFFC4B89E).copy(alpha = 0.15f), Color(0xFFC4B89E).copy(alpha = 0.1f)),
        CardTone.AppPink to DotColors(Color(0xFFFDE4E8), Color(0xFFF8A6B2).copy(alpha = 0.18f), Color(0xFFFFC8D2).copy(alpha = 0.12f)),
        CardTone.Purple to DotColors(Color(0xFFF0E8FF), Color(0xFFB77DEE).copy(alpha = 0.18f), Color(0xFFDCB4FF).copy(alpha = 0.12f)),
        CardTone.AppBlue to DotColors(Color(0xFFE8EDFF), Color(0xFF889DF0).copy(alpha = 0.18f), Color(0xFFB4C3FF).copy(alpha = 0.12f)),
        CardTone.AppYellow to DotColors(Color(0xFFFFF8E0), Color(0xFFF7CD67).copy(alpha = 0.18f), Color(0xFFFFE6A0).copy(alpha = 0.12f)),
        CardTone.AppOrange to DotColors(Color(0xFFFFF0E8), Color(0xFFE59266).copy(alpha = 0.18f), Color(0xFFFFBE96).copy(alpha = 0.12f)),
        CardTone.AppTeal to DotColors(Color(0xFFE8FAF5), Color(0xFF82D5BB).copy(alpha = 0.18f), Color(0xFFAAEBD2).copy(alpha = 0.12f)),
        CardTone.AppGreen to DotColors(Color(0xFFE8F5E8), Color(0xFF8AC68A).copy(alpha = 0.18f), Color(0xFFB4DCB4).copy(alpha = 0.12f)),
        CardTone.AppRed to DotColors(Color(0xFFFFE8E8), Color(0xFFFC736D).copy(alpha = 0.18f), Color(0xFFFFA09B).copy(alpha = 0.12f)),
        CardTone.LimeGreen to DotColors(Color(0xFFF5F8E0), Color(0xFFD1DA49).copy(alpha = 0.18f), Color(0xFFE6F082).copy(alpha = 0.12f)),
        CardTone.YellowGreen to DotColors(Color(0xFFFFFDE8), Color(0xFFECDF52).copy(alpha = 0.18f), Color(0xFFFFF58C).copy(alpha = 0.12f)),
        CardTone.Brown to DotColors(Color(0xFFF5F0E0), Color(0xFF9A835A).copy(alpha = 0.18f), Color(0xFFBEA578).copy(alpha = 0.12f)),
        CardTone.WarmPeachPink to DotColors(Color(0xFFFFF0E8), Color(0xFFE18C6F).copy(alpha = 0.18f), Color(0xFFFFB9A0).copy(alpha = 0.12f)),
    )
}
