package io.github.animalisland.compose.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PickerColors(
    val trigger: Color = Color(0xFFFFFBE7),
    val disabled: Color = Color(0xFFECE8DC),
    val value: Color = Color(0xFF8A7B66),
    val hint: Color = Color(0xFFC4B89E),
    val icon: Color = Color(0xFFA0936E),
    val panel: Color = Color(0xFFFFFDF7),
    val border: Color = Color(0xFFE8DCC8),
    val divider: Color = Color(0xFFF0E8D8),
    val heading: Color = Color(0xFFA09080),
    val item: Color = Color(0xFF725D42),
    val timeSelected: Color = Color(0xFFFFB400),
    val selectedInk: Color = Color.White,
    val confirm: Color = Color(0xFF725D42).copy(alpha = 0.10f),
)

object IslandPickerStyles {
    val datePanelWidth = 252.dp
    val rangePanelWidth = 580.dp
    val dateCellSize = 32.dp
    val rangeEndpoint = Color(0xFFFFC107)
    val openedShadow = Color(0xFFE0B800)
    val openedRing = Color(0xFFFFCC00).copy(alpha = 0.15f)
    val depth = 3.dp
    val columnGap = 8.dp
    val timeListHeight = 232.dp
    val timeItemHeight = 28.dp
    val timeItemRadius = 16.dp
    val timeItemGap = 2.dp
    fun contentWidth(seconds: Boolean) = if (seconds) 220.dp else 144.dp
}
