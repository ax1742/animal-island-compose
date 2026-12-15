package io.github.animalisland.compose.uikit.avatar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.uikit.avatar_group.AvatarGroup

object Avatar {
    @Composable
    fun Group(
        children: List<@Composable () -> Unit>, modifier: Modifier = Modifier, maxCount: Int? = null,
        maxStyle: Modifier = Modifier, size: AvatarSize? = null, customSize: Dp? = null,
        shape: AvatarShape? = null, gap: Dp = 8.dp,
    ) = AvatarGroup(children, modifier, maxCount, maxStyle, size, customSize, shape, gap)
}
