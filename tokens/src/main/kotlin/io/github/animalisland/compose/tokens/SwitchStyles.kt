package io.github.animalisland.compose.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SwitchSize { Small, Default }

data class SwitchDimensions(
    val width: Dp, val height: Dp, val knob: Dp, val leading: Dp, val trailing: Dp,
    val near: Dp, val far: Dp, val text: TextUnit,
)

object IslandSwitchStyles {
    val off = Color(0xFFD4C9B4)
    val on = Color(0xFF86D67A)
    val onHover = Color(0xFF7CCC70)
    val offBorder = Color(0xFFC4B89E)
    val offHoverBorder = Color(0xFFA89878)
    val onBorder = Color(0xFF6FBA2C)
    val onHoverBorder = Color(0xFF5A9E1E)
    val handle = Color(0xFFF7F3DF)
    val focus = Color(0xFFFFCC00)
    val border = 2.5.dp
    val focusStroke = 2.dp
    val focusOffset = 2.dp
    val spinnerSize = 11.dp
    val spinnerStroke = 2.dp
    val spinnerSweep = 270f

    fun size(value: SwitchSize) = when (value) {
        SwitchSize.Small -> SwitchDimensions(38.dp, 20.dp, 14.dp, 1.dp, 2.dp, 6.dp, 20.dp, 9.sp)
        SwitchSize.Default -> SwitchDimensions(52.dp, 28.dp, 21.dp, 2.dp, 3.dp, 8.dp, 28.dp, 11.sp)
    }
}
