
package fr.climatsolaire.data.nasa

import org.junit.Assert.*
import org.junit.Test

class FirmsMapperTest {

    @Test
    fun `map should convert valid CSV into FireHotspot`() {
        val csv = """
            latitude,longitude,bright_ti4,acq_date,acq_time,satellite,confidence,frp
            47.902,1.906,340.5,2026-08-15,1245,VIIRS_SNPP,nominal,12.4
        """.trimIndent()

        val result = FirmsMapper.map(csv)

        assertEquals(1, result.size)

        val hotspot = result.first()

        assertEquals(47.902, hotspot.latitude, 0.001)
        assertEquals(1.906, hotspot.longitude, 0.001)
        assertEquals(340.5, hotspot.brightness, 0.001)
        assertEquals("2026-08-15", hotspot.acquisitionDate)
        assertEquals("1245", hotspot.acquisitionTime)
        assertEquals("VIIRS_SNPP", hotspot.satellite)
        assertEquals("nominal", hotspot.confidence)
        assertEquals(12.4, hotspot.frp, 0.001)
    }

    @Test
    fun `map should return empty list for empty CSV`() {
        val result = FirmsMapper.map("")

        assertTrue(result.isEmpty())
    }

    @Test
    fun `map should ignore invalid rows`() {
        val csv = """
            latitude,longitude,bright_ti4,acq_date,acq_time,satellite,confidence,frp
            47.902,1.906,340.5,2026-08-15,1245,VIIRS_SNPP,nominal,12.4
            invalid,1.906,340.5,2026-08-15,1245,VIIRS_SNPP,nominal,12.4
        """.trimIndent()

        val result = FirmsMapper.map(csv)

        assertEquals(1, result.size)
    }
}
