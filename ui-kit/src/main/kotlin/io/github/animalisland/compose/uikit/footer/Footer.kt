package io.github.animalisland.compose.uikit.footer

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.islandTokens
import java.util.Calendar

@Composable
fun Footer(
    modifier: Modifier = Modifier,
    text: String = "All Rights Reserved.",
    year: Int? = null,
) {
    val displayYear = year ?: Calendar.getInstance().get(Calendar.YEAR)
    val typography = islandTokens.typography
    BasicText("© $displayYear $text", modifier.fillMaxWidth().padding(vertical = 16.dp),
        style = typography.style(typography.smallSize).copy(color = Color(0xFF807D75), textAlign = TextAlign.Center))
}

@Preview(showBackground = true)
@Composable
fun FooterPreview() {
    Footer(year = 2026)
}
