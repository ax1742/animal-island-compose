package io.github.animalisland.compose.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import io.github.animalisland.compose.motion.IslandMotionSettings
import io.github.animalisland.compose.motion.LocalIslandMotionSettings
import io.github.animalisland.compose.tokens.IslandThemes
import io.github.animalisland.compose.tokens.LocalIslandTokens
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.input.Input

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Allow only registered demos and the same settings exposed in the gallery.
        val requested = intent.getStringExtra("route")
        val initialRoute = galleryDemos.firstOrNull { it.route == requested }?.route.orEmpty()
        val initialDark = intent.getBooleanExtra("dark", false)
        val initialMotion = intent.getStringExtra("motion")?.takeIf { it == "Slow" || it == "Off" } ?: "Normal"
        setContent {
            Gallery(initialRoute, initialDark, initialMotion) { dark ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
    }
}

@Composable
private fun Gallery(initialRoute: String, initialDark: Boolean, initialMotion: String, updateSystemBars: (Boolean) -> Unit) {
    var route by rememberSaveable { mutableStateOf(initialRoute) }
    val motion = rememberSaveable { mutableStateOf(initialMotion) }
    val dark = rememberSaveable { mutableStateOf(initialDark) }
    val settings = remember { GallerySettings(motion, dark) }
    val pages = rememberSaveableStateHolder()
    val current = galleryDemos.firstOrNull { it.route == route }
    val theme = if (dark.value) IslandThemes.Dark else IslandThemes.Default
    val motionSettings = IslandMotionSettings(motion.value != "Off", if (motion.value == "Slow") 3f else 1f)
    LaunchedEffect(dark.value) { updateSystemBars(dark.value) }
    BackHandler(current != null) { route = "" }
    CompositionLocalProvider(
        LocalIslandTokens provides theme,
        LocalIslandMotionSettings provides motionSettings,
        LocalGallerySettings provides settings,
    ) {
        Column(Modifier.fillMaxSize().background(islandTokens.colors.background).safeDrawingPadding()) {
            if (current == null) {
                pages.SaveableStateProvider("directory") { GalleryDirectory { route = it.route } }
            } else {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    GalleryChip("All components 全部组件") { route = "" }
                }
                pages.SaveableStateProvider(current.route) { current.content() }
            }
        }
    }
}

@Composable
private fun GalleryDirectory(open: (GalleryDemo) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val focus = LocalFocusManager.current
    val visible = remember(query) {
        val terms = query.trim().split(Regex("\\s+")).filter(String::isNotEmpty)
        galleryDemos.filter { demo ->
            val name = galleryComponentTitle(demo.title)
            terms.all { term -> name.contains(term, ignoreCase = true) || demo.id.contains(term, ignoreCase = true) }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GalleryText("Animal Island Compose 动物岛组件画廊", true)
            GalleryText("Beta 测试版 · ${stringResource(R.string.island_build)}")
            Input(value = query, onChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = "Search components 搜索组件", label = "Search components 搜索组件",
                allowClear = true)
        }
        LazyColumn(state = listState, contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (visible.isEmpty()) item { GalleryText("No matching components 未找到匹配的组件") }
            items(visible, key = { it.route }) { demo ->
                GalleryChip(galleryComponentTitle(demo.title)) {
                    focus.clearFocus()
                    open(demo)
                }
            }
        }
    }
}
