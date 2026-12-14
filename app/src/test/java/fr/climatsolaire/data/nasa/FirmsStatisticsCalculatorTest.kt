package fr.climatsolaire.data.nasa

import org.junit.Assert.*
import org.junit.Test

class FirmsStatisticsCalculatorTest {

    @Test
    fun `calculate should return empty statistics when list is empty`() {

        val result = FirmsStatisticsCalculator.calculate(emptyList())

        assertEquals(0, result.totalDetections)
        assertNull(result.busiestDay)
        assertEquals(0, result.busiestDayDetections)
        assertNull(result.strongestDetection)
    }

    @Test
    fun `calculate should count total detections`() {

        val hotspots = listOf(
            FireHotspot(47.9, 1.9, 340.0, "2026-08-15", "1200", "VIIRS_SNPP", "nominal", 12.0),
            FireHotspot(47.8, 1.8, 350.0, "2026-08-15", "1300", "VIIRS_SNPP", "high", 25.0),
            FireHotspot(47.7, 1.7, 330.0, "2026-08-16", "1400", "VIIRS_SNPP", "nominal", 8.0)
        )

        val result = FirmsStatisticsCalculator.calculate(hotspots)

        assertEquals(3, result.totalDetections)
    }

    @Test
    fun `calculate should identify busiest day`() {

        val hotspots = listOf(
            FireHotspot(47.9, 1.9, 340.0, "2026-08-15", "1200", "VIIRS_SNPP", "nominal", 12.0),
            FireHotspot(47.8, 1.8, 350.0, "2026-08-15", "1300", "VIIRS_SNPP", "high", 25.0),
            FireHotspot(47.7, 1.7, 330.0, "2026-08-16", "1400", "VIIRS_SNPP", "nominal", 8.0)
        )

        val result = FirmsStatisticsCalculator.calculate(hotspots)

        assertEquals("2026-08-15", result.busiestDay)
        assertEquals(2, result.busiestDayDetections)
    }

    @Test
    fun `calculate should identify strongest detection`() {

        val hotspots = listOf(
            FireHotspot(47.9, 1.9, 340.0, "2026-08-15", "1200", "VIIRS_SNPP", "nominal", 12.0),
            FireHotspot(47.8, 1.8, 350.0, "2026-08-15", "1300", "VIIRS_SNPP", "high", 25.0),
            FireHotspot(47.7, 1.7, 330.0, "2026-08-16", "1400", "VIIRS_SNPP", "nominal", 8.0)
        )

        val result = FirmsStatisticsCalculator.calculate(hotspots)

        assertEquals(25.0, result.strongestDetection?.frp ?: 0.0, 0.001)
        assertEquals(47.8, result.strongestDetection?.latitude ?: 0.0, 0.001)
    }
}
