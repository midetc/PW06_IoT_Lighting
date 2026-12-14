package ua.kpi.pw06

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.pw06.data.LightingAnalytics
import ua.kpi.pw06.data.LightingMetric

class LightingAnalyticsTest {
    private val sample = listOf(
        LightingMetric("1", "Lobby", 1000L, 40f, 0.2f, "dim"),
        LightingMetric("2", "Office", 2000L, 320f, 0.8f, "bright"),
        LightingMetric("3", "Lobby", 3000L, 120f, 0.4f, "normal")
    )

    @Test
    fun averagePower_empty_isZero() {
        assertEquals(0f, LightingAnalytics.averagePower(emptyList()), 0.001f)
    }

    @Test
    fun averagePower_computesMean() {
        assertEquals(0.4666f, LightingAnalytics.averagePower(sample), 0.01f)
    }

    @Test
    fun filterByZone_allKeepsEverything() {
        assertEquals(3, LightingAnalytics.filterByZone(sample, "All").size)
    }

    @Test
    fun filterByZone_lobbyOnly() {
        val filtered = LightingAnalytics.filterByZone(sample, "Lobby")
        assertEquals(2, filtered.size)
        assertTrue(filtered.all { it.zone == "Lobby" })
    }

    @Test
    fun filterByPeriod_edges() {
        val filtered = LightingAnalytics.filterByPeriod(sample, 1500L, 2500L)
        assertEquals(1, filtered.size)
        assertEquals("Office", filtered.first().zone)
    }

    @Test
    fun statusFromLux_boundaries() {
        assertEquals("dim", LightingAnalytics.statusFromLux(10f))
        assertEquals("normal", LightingAnalytics.statusFromLux(100f))
        assertEquals("bright", LightingAnalytics.statusFromLux(500f))
    }

    @Test
    fun estimatedDailyKwh_nonNegative() {
        assertTrue(LightingAnalytics.estimatedDailyKwh(0.5f) > 0f)
        assertEquals(0f, LightingAnalytics.estimatedDailyKwh(-1f), 0.001f)
    }

    @Test
    fun sortByPowerDesc_ordersCorrectly() {
        val sorted = LightingAnalytics.sortByPowerDesc(sample)
        assertEquals("Office", sorted.first().zone)
        assertEquals("Lobby", sorted.last().zone)
    }
}
