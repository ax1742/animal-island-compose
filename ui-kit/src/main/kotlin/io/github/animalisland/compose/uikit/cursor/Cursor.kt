package io.github.animalisland.compose.uikit.cursor

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.uikit.R

enum class CursorType { Default, Raindrop }

@Composable
fun Cursor(
    modifier: Modifier = Modifier,
    type: CursorType = CursorType.Default,
    forceAll: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val size = with(LocalDensity.current) { 32.dp.roundToPx().coerceIn(1, 128) }
    val editing = LocalView.current.isInEditMode
    val icon = remember(context, size, type, editing) {
        if (Build.VERSION.SDK_INT < 24 || editing) PointerIcon.Default else {
            val (resource, x, y) = when (type) {
                CursorType.Default -> Triple(R.drawable.island_cursor_arrow, 8f, 5f)
                CursorType.Raindrop -> Triple(R.drawable.island_cursor_rain, 16f, 6f)
            }
            val drawable = context.getDrawable(resource)
            if (drawable == null) PointerIcon.Default else {
                val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                drawable.setBounds(0, 0, size, size)
                drawable.draw(Canvas(bitmap))
                PointerIcon(android.view.PointerIcon.create(bitmap, x * size / 32f, y * size / 32f))
            }
        }
    }
    val nativeSelection = LocalTextSelectionColors.current
    val selection = if (type == CursorType.Raindrop) nativeSelection else
        TextSelectionColors(handleColor = Color(0xFF794F27), backgroundColor = Color(0xFFE9C46A))
    CompositionLocalProvider(LocalTextSelectionColors provides selection) {
        Box(modifier.pointerHoverIcon(icon, overrideDescendants = forceAll)) { content() }
    }
}

@Preview(showBackground = true)
@Composable
fun CursorPreview() {
    Cursor(Modifier.background(Color(0xFFF8F8F0)).padding(16.dp)) { BasicText("Pointer surface") }
}
