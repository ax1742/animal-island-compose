package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

enum class TitleVariant { Ribbon, Layer, Tab }

data class TitlePalette(val front: Color, val back: Color, val fold: Color, val text: Color)

object IslandTitleStyles {
    val hoverScale = 1.06f
    fun font(size: IslandSize) = when (size) {
        IslandSize.Small -> 14.sp
        IslandSize.Middle -> 20.sp
        IslandSize.Large -> 28.sp
    }

    val tones = mapOf(
        CardTone.Default to TitlePalette(Color(0xFF27D039), Color(0xFF20992A), Color(0xFF115017), Color.White),
        CardTone.AppPink to TitlePalette(Color(0xFFF8A6B2), Color(0xFFE06880), Color(0xFFA03060), Color(0xFFFFFFFF)),
        CardTone.Purple to TitlePalette(Color(0xFFB77DEE), Color(0xFF9050D0), Color(0xFF5A1A9A), Color(0xFFFFFFFF)),
        CardTone.AppBlue to TitlePalette(Color(0xFF889DF0), Color(0xFF5068D8), Color(0xFF2030A0), Color(0xFFFFFFFF)),
        CardTone.AppYellow to TitlePalette(Color(0xFFF7CD67), Color(0xFFD4A030), Color(0xFF8A6010), Color(0xFF725D42)),
        CardTone.AppOrange to TitlePalette(Color(0xFFE59266), Color(0xFFC06A30), Color(0xFF7A3A10), Color(0xFFFFFFFF)),
        CardTone.AppTeal to TitlePalette(Color(0xFF82D5BB), Color(0xFF40A880), Color(0xFF186048), Color(0xFFFFFFFF)),
        CardTone.AppGreen to TitlePalette(Color(0xFF8AC68A), Color(0xFF509050), Color(0xFF205020), Color(0xFFFFFFFF)),
        CardTone.AppRed to TitlePalette(Color(0xFFFC736D), Color(0xFFD43030), Color(0xFF900010), Color(0xFFFFFFFF)),
        CardTone.LimeGreen to TitlePalette(Color(0xFFD1DA49), Color(0xFF90A010), Color(0xFF485800), Color(0xFF3D5A1A)),
        CardTone.YellowGreen to TitlePalette(Color(0xFFECDF52), Color(0xFFC0B010), Color(0xFF706800), Color(0xFF725D42)),
        CardTone.Brown to TitlePalette(Color(0xFF9A835A), Color(0xFF705830), Color(0xFF3A2810), Color(0xFFFFFFFF)),
        CardTone.WarmPeachPink to TitlePalette(Color(0xFFE18C6F), Color(0xFFB85A30), Color(0xFF6A2A10), Color(0xFFFFFFFF)),
    )
}
