package io.github.animalisland.compose.uikit.chart

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt

internal data class ChartPolarPlot(val center: Offset, val radius: Float, val axes: Int)

internal data class ChartPointIdentity(
    val seriesIndex: Int,
    val dataIndex: Int,
    val seriesName: String,
    val name: String,
)

internal val PlotPoint.identity: ChartPointIdentity
    get() = ChartPointIdentity(event.seriesIndex, event.dataIndex, event.seriesName, event.name)

internal fun PlotScene.directMark(position: Offset): ChartMark? =
    marks.asSequence().filter { it.hit(position) }.minByOrNull { (it.center - position).getDistanceSquared() }

internal fun PlotScene.hoverMark(position: Offset, shared: Boolean, proximityPx: Float): ChartMark? {
    directMark(position)?.let { return it }
    val polar = polarPlot
    if (polar != null) {
        if ((position - polar.center).getDistanceSquared() > polar.radius * polar.radius) return null
    } else if (plot?.contains(position) != true) {
        return null
    }
    val nearest = if (!shared) {
        marks.minByOrNull { (it.center - position).getDistanceSquared() }
    } else {
        val positionAngle = polar?.let { atan2(position.x - it.center.x, it.center.y - position.y).toDouble() }
        marks.minWithOrNull(compareBy<ChartMark> { mark ->
            when {
                polar != null && positionAngle != null -> 1 - cos(positionAngle - 2 * PI * mark.point.event.dataIndex / polar.axes)
                mark.point.event.type == ChartType.Bar -> abs(position.y - (mark.axis ?: mark.center.y)).toDouble()
                else -> abs(position.x - (mark.axis ?: mark.center.x)).toDouble()
            }
        }.thenBy { (it.center - position).getDistanceSquared() })
    }
    return nearest?.takeIf { shared || (it.center - position).getDistanceSquared() <= proximityPx * proximityPx }
}

internal fun PlotScene.relatedMarks(active: ChartMark, shared: Boolean): List<ChartMark> {
    if (!shared) return listOf(active)
    return marks.filter { candidate ->
        if (active.point.event.type == ChartType.Time) candidate.point.x == active.point.x
        else candidate.point.event.dataIndex == active.point.event.dataIndex
    }
}

internal fun chartTooltipOffset(anchor: Offset, viewport: IntSize, panel: IntSize, padding: Int, gap: Int): IntOffset {
    val roomX = (viewport.width - panel.width).coerceAtLeast(0)
    val roomY = (viewport.height - panel.height).coerceAtLeast(0)
    val marginX = padding.coerceIn(0, roomX / 2)
    val marginY = padding.coerceIn(0, roomY / 2)
    val x = anchor.x.roundToInt()
    val y = anchor.y.roundToInt()
    val preferredX = if (x + gap <= roomX - marginX) x + gap else x - gap - panel.width
    val preferredY = if (y - gap - panel.height >= marginY) y - gap - panel.height else y + gap
    return IntOffset(
        preferredX.coerceIn(marginX, roomX - marginX),
        preferredY.coerceIn(marginY, roomY - marginY),
    )
}
