
package fr.climatsolaire.data.nasa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class NasaPowerMapperTest {

    // Création d'une fausse réponse NASA POWER
    // pour tester le Mapper sans connexion Internet.
    private fun createResponse(
        temperature: Map<String, Double>,
        radiation: Map<String, Double>
    ): NasaPowerResponse {

        return NasaPowerResponse(
            type = "Feature",
            geometry = Geometry(
                type = "Point",
                coordinates = listOf(2.35, 48.85)
            ),
            properties = Properties(
                parameter = mapOf(
                    "T2M" to temperature,
                    "ALLSKY_SFC_SW_DWN" to radiation
                )
            ),
            header = Header(
                title = "NASA POWER",
                api = ApiInfo(
                    version = "v2",
                    name = "POWER"
                )
            ),
            parameters = emptyMap(),
            times = Times()
        )
    }

    @Test
    fun toDailyWeather_shouldReturnChronologicalData() {
        val response = createResponse(
            temperature = mapOf(
                "20250102" to 12.0,
                "20250101" to 10.0
            ),
            radiation = mapOf(
                "20250102" to 3.0,
                "20250101" to 2.0
            )
        )

        val result = response.toDailyWeather()

        assertEquals(2, result.size)
        assertEquals("20250101", result[0].date)
        assertEquals("20250102", result[1].date)
    }

    @Test
    fun toMonthlyWeather_shouldReturnCorrectData() {
        val response = createResponse(
            temperature = mapOf(
                "202501" to 8.0,
                "202502" to 10.0
            ),
            radiation = mapOf(
                "202501" to 2.0,
                "202502" to 3.0
            )
        )

        val result = response.toMonthlyWeather()

        assertEquals(2, result.size)
        assertEquals("202501", result[0].period)
        assertEquals(8.0, result[0].temperature, 0.001)
        assertEquals(3.0, result[1].solarRadiation, 0.001)
    }

    @Test
    fun toAnnualWeather_shouldCalculateWeightedAverages() {
        val response = createResponse(
            temperature = mapOf(
                "202401" to 10.0,
                "202402" to 20.0
            ),
            radiation = mapOf(
                "202401" to 2.0,
                "202402" to 4.0
            )
        )

        val result = response.toAnnualWeather()

        assertEquals(1, result.size)
        assertEquals("2024", result[0].year)

        // 2024 est une année bissextile :
        // janvier = 31 jours, février = 29 jours.
        assertEquals(
            (10.0 * 31 + 20.0 * 29) / 60,
            result[0].temperature,
            0.001
        )

        assertEquals(
            (2.0 * 31 + 4.0 * 29) / 60,
            result[0].averageDailySolarRadiation,
            0.001
        )

        assertEquals(
            178.0,
            result[0].totalSolarRadiation,
            0.001
        )
    }

    @Test
    fun toClimatology_shouldReturnMonthsInCorrectOrder() {
        val response = createResponse(
            temperature = mapOf(
                "FEB" to 8.0,
                "JAN" to 5.0,
                "ANN" to 12.0
            ),
            radiation = mapOf(
                "FEB" to 3.0,
                "JAN" to 2.0,
                "ANN" to 4.0
            )
        )

        val result = response.toClimatology()

        assertEquals(2, result.months.size)
        assertEquals("JAN", result.months[0].month)
        assertEquals("FEB", result.months[1].month)

        assertNotNull(result.annual)
        assertEquals(12.0, result.annual!!.temperature, 0.001)
    }

    @Test
    fun mapper_shouldIgnoreMissingValues() {
        val response = createResponse(
            temperature = mapOf(
                "202501" to 10.0,
                "202502" to -999.0
            ),
            radiation = mapOf(
                "202501" to 2.0,
                "202502" to 3.0
            )
        )

        val result = response.toMonthlyWeather()

        assertEquals(1, result.size)
        assertEquals("202501", result[0].period)
    }
}
