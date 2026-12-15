package io.github.animalisland.compose.uikit.skeleton_avatar

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.skeleton.SkeletonSurface

enum class SkeletonAvatarShape { Circle, Square }

@Composable
fun SkeletonAvatar(
    modifier: Modifier = Modifier,
    size: IslandSize = IslandSize.Middle,
    active: Boolean = true,
    shape: SkeletonAvatarShape = SkeletonAvatarShape.Circle,
) {
    val (width, height) = when (size) {
        IslandSize.Small -> 32.dp to 32.dp
        IslandSize.Middle -> 44.dp to 44.dp
        IslandSize.Large -> 56.dp to 56.dp
    }
    SkeletonSurface(modifier.size(width, height), active, if (shape == SkeletonAvatarShape.Circle) CircleShape else RoundedCornerShape(12.dp))
}

@Preview(showBackground = true)
@Composable
fun SkeletonAvatarPreview() {
    SkeletonAvatar(active = false)
}
