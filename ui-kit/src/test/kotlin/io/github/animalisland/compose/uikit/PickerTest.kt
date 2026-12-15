package io.github.animalisland.compose.uikit

import androidx.compose.ui.graphics.luminance
import io.github.animalisland.compose.tokens.IslandThemes
import io.github.animalisland.compose.uikit.time_picker.PickerTime
import io.github.animalisland.compose.uikit.time_picker.hasSeconds
import org.junit.Assert.*
import org.junit.Test

class PickerTest {
    @Test fun displayFormatDoesNotChangeCommittedTime() {
        val time = requireNotNull(PickerTime.parse("13:5:7"))
        assertEquals("01:05 PM", time.format("hh:mm A"))
        assertEquals("13:05", time.format("HH:mm"))
        assertEquals("13:05:07", time.serialized())
        assertEquals("00:00:00", PickerTime.parse("0:0")?.serialized())
        assertEquals("12:00 am", PickerTime(0,0,0).format("hh:mm a"))
    }

    @Test fun strictClockRanges() {
        for (input in listOf("24:00", "23:60", "10:20:60", "7", "1:2:", "1:2 PM", "-1:2", "001:1")) {
            assertNull(input, PickerTime.parse(input))
        }
    }

    @Test fun escapedTokensAreLiteral() {
        assertFalse(hasSeconds("HH:mm [ss]"))
        assertFalse(hasSeconds("H:m:s"))
        assertTrue(hasSeconds("HH:mm:ss"))
        assertEquals("08:09 ss", PickerTime(8, 9, 20).format("HH:mm [ss]"))
    }

    @Test fun darkPanelHasContrastingText() {
        val p = IslandThemes.Dark.picker
        for ((fg, bg) in listOf(p.value to p.trigger, p.hint to p.trigger, p.item to p.panel,
            p.heading to p.panel, p.selectedInk to p.timeSelected, p.value to p.confirm)) {
            val a = fg.luminance()
            val b = bg.luminance()
            assertTrue((maxOf(a,b)+0.05f) / (minOf(a,b)+0.05f) >= 4.5f)
        }
    }
}
