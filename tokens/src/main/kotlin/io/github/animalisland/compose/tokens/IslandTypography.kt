package io.github.animalisland.compose.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

object IslandFonts {
    val Nunito = FontFamily(
        Font(R.font.nunito_latin_500_normal, FontWeight.Medium),
        Font(R.font.nunito_latin_700_normal, FontWeight.Bold),
        Font(R.font.nunito_latin_900_normal, FontWeight.Black),
    )

    val NotoSansSc = FontFamily(
        Font(R.font.noto_sans_sc_chinese_simplified_400_normal, FontWeight.Normal),
        Font(R.font.noto_sans_sc_chinese_simplified_500_normal, FontWeight.Medium),
        Font(R.font.noto_sans_sc_chinese_simplified_700_normal, FontWeight.Bold),
    )
}

@Immutable
data class IslandTypography(
    val fontFamily: FontFamily = IslandFonts.Nunito,
    val chineseFontFamily: FontFamily = IslandFonts.NotoSansSc,
    val smallSize: TextUnit = 12.sp,
    val baseSize: TextUnit = 14.sp,
    val largeSize: TextUnit = 16.sp,
    val lineHeightRatio: Float = 1.5715f,
) {
    fun style(
        size: TextUnit = baseSize,
        weight: FontWeight = FontWeight.Normal,
        family: FontFamily = fontFamily,
    ): TextStyle = TextStyle(
        fontFamily = family,
        fontSize = size,
        fontWeight = weight,
        lineHeight = size * lineHeightRatio,
    )
}
