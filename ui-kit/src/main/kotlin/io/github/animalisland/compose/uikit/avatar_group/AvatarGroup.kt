package io.github.animalisland.compose.uikit.avatar_group

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.uikit.avatar.Avatar
import io.github.animalisland.compose.uikit.avatar.AvatarGroupStyle
import io.github.animalisland.compose.uikit.avatar.AvatarShape
import io.github.animalisland.compose.uikit.avatar.AvatarSize
import io.github.animalisland.compose.uikit.avatar.LocalAvatarGroupStyle

@Composable
fun AvatarGroup(
    children: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
    maxCount: Int? = null,
    maxStyle: Modifier = Modifier,
    size: AvatarSize? = null,
    customSize: Dp? = null,
    shape: AvatarShape? = null,
    gap: Dp = 8.dp,
) {
    val visible = maxCount?.takeIf { it > 0 }?.coerceAtMost(children.size) ?: children.size
    CompositionLocalProvider(LocalAvatarGroupStyle provides AvatarGroupStyle(size, customSize, shape)) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(-gap), verticalAlignment = Alignment.CenterVertically) {
            children.take(visible).forEach { it() }
            val overflow = children.size - visible
            if (overflow > 0) Avatar(modifier = maxStyle, children = "+$overflow")
        }
    }
}

@Preview
@Composable
private fun AvatarGroupPreview() {
    val children: List<@Composable () -> Unit> = listOf({ Avatar(children = "AI") }, { Avatar(children = "M") })
    AvatarGroup(children, maxCount = 1, shape = AvatarShape.Square)
}
