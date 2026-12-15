package io.github.animalisland.compose.uikit.background

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.BackgroundType
import io.github.animalisland.compose.tokens.DotColors
import io.github.animalisland.compose.tokens.IslandBackgroundStyles
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.internal.IslandScene

@Composable
fun Background(
    modifier: Modifier = Modifier,
    type: BackgroundType = BackgroundType.Default,
    content: @Composable () -> Unit,
) {
    val dots = IslandBackgroundStyles.dots[type]
    val scene = when (type) {
        BackgroundType.SweetCorner -> IslandScene.SweetCorner
        BackgroundType.CoffeeBreak -> IslandScene.CoffeeBreak
        else -> null
    }
    val wallpaper = when {
        dots != null -> Modifier.drawBehind { drawDots(dots) }
        type == BackgroundType.Grid -> Modifier.drawBehind { drawGrid() }
        type == BackgroundType.Sprinkles -> sprinkleWallpaper()
        else -> Modifier.background(IslandBackgroundStyles.sceneBase)
    }
    Box(modifier.fillMaxWidth().then(wallpaper)) {
        if (scene != null) Image(painterResource(scene.resource), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        content()
    }
}

internal fun DrawScope.drawDots(colors: DotColors) {
    drawRect(colors.base)
    val style = IslandBackgroundStyles
    positions(style.smallStep.toPx(), style.smallOffset.toPx()) { drawCircle(colors.small, style.smallRadius.toPx(), it) }
    positions(style.largeStep.toPx(), 0f) { drawCircle(colors.large, style.largeRadius.toPx(), it) }
}

private fun DrawScope.positions(step: Float, offset: Float, draw: (Offset) -> Unit) {
    var y = offset - step
    while (y < size.height + step) {
        var x = offset - step
        while (x < size.width + step) {
            draw(Offset(x, y))
            x += step
        }
        y += step
    }
}

private fun DrawScope.drawGrid() {
    val style = IslandBackgroundStyles
    drawRect(style.gridBase)
    val gap = style.gridStep.toPx()
    var line = 0f
    while (line < size.width) {
        drawLine(style.gridLine, Offset(line, 0f), Offset(line, size.height), 1.dp.toPx())
        line += gap
    }
    line = 0f
    while (line < size.height) {
        drawLine(style.gridLine, Offset(0f, line), Offset(size.width, line), 1.dp.toPx())
        line += gap
    }
}

@Composable
private fun sprinkleWallpaper(): Modifier {
    val first = ImageBitmap.imageResource(R.drawable.island_sprinkles_1)
    val second = ImageBitmap.imageResource(R.drawable.island_sprinkles_2)
    val third = ImageBitmap.imageResource(R.drawable.island_sprinkles_3)
    return Modifier.drawBehind {
        drawRect(IslandBackgroundStyles.sceneBase)
        tile(third, IntSize(255.dp.roundToPx(), 215.dp.roundToPx()), IntOffset(90.dp.roundToPx(), 60.dp.roundToPx()))
        tile(second, IntSize(230.dp.roundToPx(), 195.dp.roundToPx()), IntOffset(45.dp.roundToPx(), 30.dp.roundToPx()))
        tile(first, IntSize(190.dp.roundToPx(), 170.dp.roundToPx()), IntOffset.Zero)
    }
}

private fun DrawScope.tile(bitmap: ImageBitmap, period: IntSize, offset: IntOffset) {
    var y = offset.y - period.height
    while (y < size.height) {
        var x = offset.x - period.width
        while (x < size.width) {
            drawImage(bitmap, dstOffset = IntOffset(x, y), dstSize = period)
            x += period.width
        }
        y += period.height
    }
}

@Preview
@Composable
fun BackgroundPreview() {
    Background(type = BackgroundType.DotsPink) { BasicText("Pattern", Modifier.padding(24.dp)) }
}
