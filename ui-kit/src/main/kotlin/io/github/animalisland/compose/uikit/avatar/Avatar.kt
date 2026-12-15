package io.github.animalisland.compose.uikit.avatar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.internal.IslandBitmap
import io.github.animalisland.compose.uikit.internal.rememberIslandBitmap

enum class AvatarShape { Circle, Square }
enum class AvatarSize(val diameter: Dp, internal val font: Int) {
    Small(32.dp, 14), Middle(40.dp, 16), Large(48.dp, 20),
}

internal data class AvatarGroupStyle(val size: AvatarSize?, val customSize: Dp?, val shape: AvatarShape?)
internal val LocalAvatarGroupStyle = staticCompositionLocalOf<AvatarGroupStyle?> { null }

@Composable
fun Avatar(
    modifier: Modifier = Modifier,
    shape: AvatarShape? = null,
    size: AvatarSize? = null,
    customSize: Dp? = null,
    src: String? = null,
    painter: Painter? = null,
    alt: String? = null,
    icon: (@Composable () -> Unit)? = null,
    gap: Dp = 4.dp,
    onError: (() -> Boolean)? = null,
    children: String? = null,
) {
    val group = LocalAvatarGroupStyle.current
    val preset = size ?: group?.size ?: AvatarSize.Middle
    val custom = customSize ?: group?.customSize?.takeIf { size == null }
    val diameter = (custom ?: preset.diameter).coerceAtLeast(1.dp)
    val font = if (custom == null) preset.font.sp else (diameter.value * 0.4f).coerceAtLeast(12f).sp
    val silhouette = if ((shape ?: group?.shape) == AvatarShape.Square) RoundedCornerShape(8.dp) else CircleShape
    val tokens = islandTokens
    val maxPixels = with(LocalDensity.current) { diameter.roundToPx().coerceIn(32, 2048) }
    val response by rememberIslandBitmap(src, maxPixels)
    var fallbackAllowed by remember(src) { mutableStateOf(true) }
    LaunchedEffect(src, response) {
        if (src != null && response == IslandBitmap.Error) fallbackAllowed = onError?.invoke() != false
    }
    val image = response as? IslandBitmap.Ready
    val placeholder = painter == null && image == null
    Box(modifier.size(diameter).clip(silhouette).background(tokens.colors.primaryBackground, silhouette)
        .then(if ((placeholder || group != null)) Modifier.border(2.dp, tokens.colors.background, silhouette) else Modifier)
        .then(if ((!placeholder && alt != null) || (placeholder && children.isNullOrEmpty())) {
            Modifier.semantics { role = Role.Image; contentDescription = alt ?: "avatar" }
        } else Modifier), contentAlignment = Alignment.Center) {
        when {
            painter != null -> Image(painter, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            image != null -> Image(image.bitmap, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            fallbackAllowed && icon != null -> Box(Modifier.padding(gap.coerceIn(0.dp, diameter / 3))) { icon() }
            fallbackAllowed && !children.isNullOrEmpty() -> BasicText(children,
                Modifier.padding(horizontal = gap.coerceIn(0.dp, diameter / 3)),
                style = tokens.typography.style(size = font, weight = FontWeight.SemiBold).copy(color = tokens.colors.primary.normal),
                maxLines = 1, softWrap = false, autoSize = TextAutoSize.StepBased(4.sp, font, 0.5.sp))
            fallbackAllowed -> Image(painterResource(R.drawable.island_avatar_user), null, Modifier.size(diameter / 2))
        }
    }
}

@Preview
@Composable
private fun AvatarPreview() {
    Avatar(children = "岛")
}
