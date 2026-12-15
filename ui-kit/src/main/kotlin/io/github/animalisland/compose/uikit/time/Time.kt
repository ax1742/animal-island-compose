package io.github.animalisland.compose.uikit.time

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.rememberIslandCyclePhase
import io.github.animalisland.compose.tokens.islandTokens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay

enum class TimeLocale { En, ZhCn }
enum class TimeVariant { Default, Game }

private val dayTokens = Regex("""\[[^]]*]|YYYY|YY|MMMM|MMM|MM|M|DD|D|dddd|ddd|dd|d|HH|H|hh|h|mm|m|ss|s|A|a|ZZ|Z""")
private val dayPatterns = mapOf(
    "YYYY" to "yyyy", "YY" to "yy", "DD" to "dd", "D" to "d",
    "dddd" to "EEEE", "ddd" to "EEE", "dd" to "EEE", "A" to "a", "a" to "a",
    "Z" to "XXX", "ZZ" to "Z",
)
internal fun formatTime(calendar: Calendar, template: String, locale: Locale): String = dayTokens.replace(template) { match ->
    val token = match.value
    when {
        token.startsWith("[") -> token.drop(1).dropLast(1)
        token == "d" -> (calendar.get(Calendar.DAY_OF_WEEK) - 1).toString()
        else -> {
            val formatted = SimpleDateFormat(dayPatterns[token] ?: token, locale)
                .apply { timeZone = calendar.timeZone }.format(calendar.time)
            when (token) {
                "a" -> formatted.lowercase(locale)
                "dd" -> formatted.takeLast(2).takeIf { locale.language == "zh" } ?: formatted.take(2)
                else -> formatted
            }
        }
    }
}

@Composable
fun Time(
    modifier: Modifier = Modifier, variant: TimeVariant = TimeVariant.Default,
    weekdayFormat: String = "dddd", dateFormat: String? = null, locale: TimeLocale = TimeLocale.En,
    previewEpochMillis: Long? = null,
) {
    val now by produceState<Long?>(null, previewEpochMillis) {
        if (previewEpochMillis != null) value = previewEpochMillis
        else while (true) {
            val stamp = System.currentTimeMillis()
            value = stamp
            delay(1_000 - Math.floorMod(stamp, 1_000L))
        }
    }
    val calendar = remember(now) { now?.let { Calendar.getInstance().apply { timeInMillis = it } } }
    val language = if (locale == TimeLocale.ZhCn) Locale.SIMPLIFIED_CHINESE else Locale.ENGLISH
    val monthDay = calendar?.let { formatTime(it, dateFormat ?: if (locale == TimeLocale.ZhCn) "M月D日" else "MMM D", language) }.orEmpty()
    val weekday = calendar?.let { formatTime(it, weekdayFormat, language) }.orEmpty()
    val hour = calendar?.get(Calendar.HOUR_OF_DAY)?.toString()?.padStart(2, '0') ?: "--"
    val minute = calendar?.get(Calendar.MINUTE)?.toString()?.padStart(2, '0') ?: "--"
    val game = variant == TimeVariant.Game
    val ink = Color(0xFF8B7355)
    val tokens = islandTokens
    val shape = RoundedCornerShape(20.dp)
    val visibility = remember { MutableTransitionState(false).apply { targetState = true } }
    val animation = rememberTransition(visibility, label = "Clock entry")
    val spec = islandAnimationSpec<Float>(IslandTransition.ClockEnter)
    val opacity by animation.animateFloat(transitionSpec = { spec }, label = "Clock opacity") { if (it) 1f else 0f }
    val blink by rememberIslandCyclePhase(IslandCycles.ClockBlink, LocalWindowInfo.current.isWindowFocused, label = "Clock colon")
    Column(modifier.graphicsLayer { alpha = opacity }.then(
        if (game) Modifier.padding(50.dp)
        else Modifier.shadow(2.dp, shape).background(tokens.colors.background, shape)
            .padding(start = 32.dp, top = 20.dp, end = 32.dp, bottom = 15.dp)
    ).width(IntrinsicSize.Max).clearAndSetSemantics { contentDescription = "$hour:$minute, $weekday $monthDay" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (game) 6.dp else tokens.spacing.md)) {
        val style = tokens.typography.style(size = (if (game) 40 else 44).sp, weight = FontWeight.Black)
            .copy(color = ink, letterSpacing = (if (game) 2 else 1).sp, fontFeatureSettings = "tnum")
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(hour, style = style, maxLines = 1, softWrap = false)
            BasicText(":", Modifier.offset(y = if (game) (-3).dp else (-5).dp).padding(horizontal = 2.dp)
                .graphicsLayer { alpha = blink }, style = style, maxLines = 1, softWrap = false)
            BasicText(minute, style = style, maxLines = 1, softWrap = false)
        }
        if (game) {
            Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x599F927D), CircleShape))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                BasicText(monthDay, style = tokens.typography.style(size = 22.sp, weight = FontWeight.ExtraBold)
                    .copy(color = ink, letterSpacing = 2.sp), maxLines = 1)
                BasicText(weekday, Modifier.background(Color(0xFFFFFBE7), CircleShape).padding(horizontal = 16.dp, vertical = 6.dp),
                    style = tokens.typography.style(size = 15.sp, weight = FontWeight.Black).copy(color = ink), maxLines = 1)
            }
        } else {
            Row(Modifier.background(tokens.colors.primaryBackground, CircleShape).padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(tokens.spacing.xs)) {
                val detail = tokens.typography.style(size = tokens.typography.smallSize, weight = FontWeight.Bold)
                BasicText(weekday.uppercase(language), style = detail.copy(color = tokens.colors.primary.normal,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp))
                BasicText("·", style = detail.copy(color = tokens.colors.textSecondary))
                BasicText(monthDay, style = detail.copy(color = tokens.colors.textSecondary, fontFeatureSettings = "tnum"))
            }
        }
    }
}

@Preview
@Composable
private fun TimePreview() { Time(previewEpochMillis = 1_800_000_000_000L) }
