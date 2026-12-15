package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class TagSize(val height: Int, val padding: Int, val font: Int) {
    Small(24, 10, 12), Medium(32, 12, 14), Large(40, 16, 16),
}
enum class TagVariant { Solid, Outlined, Dashed, Soft }
enum class TagColor(internal val strong: Long, internal val fill: Long, internal val text: Long) {
    Default(0xFFF7F3DF, 0xFFF5F0E6, 0xFF8F734F),
    AppPink(0xFFF8A6B2, 0xFFFCE4EC, 0xFFC2185B),
    Purple(0xFFB77DEE, 0xFFF3E5F5, 0xFF7B1FA2),
    AppBlue(0xFF889DF0, 0xFFE6F0FF, 0xFF1565C0),
    AppYellow(0xFFF7CD67, 0xFFFFF8E1, 0xFFF9A825),
    AppOrange(0xFFE59266, 0xFFFFF3E0, 0xFFE65100),
    AppTeal(0xFF82D5BB, 0xFFE0F2F1, 0xFF00695C),
    AppGreen(0xFF8AC68A, 0xFFE8F5E9, 0xFF2E7D32),
    AppRed(0xFFFC736D, 0xFFFFEBEE, 0xFFC62828),
    LimeGreen(0xFFD1DA49, 0xFFF1F8E9, 0xFF558B2F),
    YellowGreen(0xFFECDF52, 0xFFF9FBE7, 0xFF827717),
    Brown(0xFF9A835A, 0xFFEFEBE9, 0xFF4E342E),
    WarmPeachPink(0xFFE18C6F, 0xFFFBE9E7, 0xFFBF360C),
}

object TagStyles {
    val borderWidth = 1.5.dp
    val closeTarget = 16.dp
    val closeFont = 14.sp
    val focusColor = Color(0xFFF5C31C)

    fun fill(variant: TagVariant, color: TagColor) = when (variant) {
        TagVariant.Solid -> Color(color.strong)
        TagVariant.Soft -> Color(color.fill)
        else -> Color.Transparent
    }

    fun text(variant: TagVariant, color: TagColor) = when {
        variant == TagVariant.Soft || color == TagColor.Default -> Color(color.text)
        variant == TagVariant.Solid -> Color.White
        else -> Color(color.strong)
    }

    fun border(variant: TagVariant, color: TagColor) = when {
        variant == TagVariant.Soft -> Color.Transparent
        color != TagColor.Default -> Color(color.strong)
        variant == TagVariant.Solid -> Color(0xFFD4C4A8)
        else -> Color(0xFFC4B89E)
    }
}
