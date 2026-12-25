package io.github.halilozel1903.wearwidgets

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ChartMathTest {

    @Test
    fun trendUsesItsOwnRange() {
        assertEquals(listOf(0f, 0.5f, 1f), trendFractions(listOf(60f, 65f, 70f)))
    }

    @Test
    fun flatTrendSitsInTheMiddle() {
        assertEquals(listOf(0.5f, 0.5f), trendFractions(listOf(7f, 7f)))
        assertEquals(emptyList(), trendFractions(emptyList()))
    }

    @Test
    fun barsAreMeasuredFromZero() {
        assertEquals(listOf(0.5f, 1f, 0f), barFractions(listOf(20f, 40f, 0f)))
        assertEquals(listOf(0f, 0f), barFractions(listOf(0f, 0f)))
    }

    @Test
    fun templatesRejectValuesTheyCannotDraw() {
        assertFailsWith<IllegalArgumentException> { WidgetTemplate.Ring("a", "b", Float.NaN) }
        assertFailsWith<IllegalArgumentException> { WidgetTemplate.Bars("a", "b", emptyList()) }
        assertFailsWith<IllegalArgumentException> { WidgetTemplate.Bars.Bar("M", -1f) }
        assertFailsWith<IllegalArgumentException> { WidgetTemplate.Rows(emptyList()) }
        assertFailsWith<IllegalArgumentException> { WidgetTemplate.Counter("a", 1, step = 0) }
        assertFailsWith<IllegalArgumentException> { WidgetTemplate.Counter("a", -1) }
    }
}
