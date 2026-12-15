package io.github.animalisland.compose.uikit.skeleton_button

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.skeleton.SkeletonSurface

@Composable
fun SkeletonButton(
    modifier: Modifier = Modifier,
    size: IslandSize = IslandSize.Middle,
    active: Boolean = true,
) {
    val (width, height) = when (size) {
        IslandSize.Small -> 80.dp to 32.dp
        IslandSize.Middle -> 100.dp to 45.dp
        IslandSize.Large -> 130.dp to 48.dp
    }
    SkeletonSurface(modifier.size(width, height), active, RoundedCornerShape(50.dp))
}

@Preview(showBackground = true)
@Composable
fun SkeletonButtonPreview() {
    SkeletonButton(active = false)
}
