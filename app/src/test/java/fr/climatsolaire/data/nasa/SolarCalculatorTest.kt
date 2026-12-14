
package fr.climatsolaire.data.nasa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SolarCalculatorTest {

    @Test
    fun calculateMonthlyProduction_shouldReturnCorrectValue() {
        val weather = listOf(
            MonthlyWeather(
                period = "202504",
                temperature = 15.0,
                solarRadiation = 3.5
            )
        )

        val result = SolarCalculator.calculateMonthlyProduction(
            weatherData = weather,
            installedPowerKwp = 3.0,
            performanceRatio = 0.80
        )

        assertEquals(1, result.size)
        assertEquals(105.0, result[0].solarIrradiation, 0.01)
        assertEquals(252.0, result[0].productionKwh, 0.01)
    }

    @Test
    fun calculateMonthlyProduction_shouldHandleLeapYear() {
        val weather = listOf(
            MonthlyWeather("202402", 8.0, 2.0)
        )

        val result = SolarCalculator.calculateMonthlyProduction(
            weatherData = weather,
            installedPowerKwp = 1.0,
            performanceRatio = 1.0
        )

        assertEquals(58.0, result[0].productionKwh, 0.01)
    }

    @Test
    fun calculateAnnualProduction_shouldReturnCorrectTotal() {
        val weather = listOf(
            MonthlyWeather("202501", 5.0, 2.0),
            MonthlyWeather("202502", 8.0, 3.0)
        )

        val result = SolarCalculator.calculateAnnualProduction(
            weatherData = weather,
            installedPowerKwp = 1.0,
            performanceRatio = 1.0
        )

        assertEquals(146.0, result.totalProductionKwh, 0.01)
        assertEquals(146.0, result.totalSolarIrradiation, 0.01)
        assertEquals(2, result.months.size)
    }

    @Test
    fun calculateMonthlyProduction_shouldRejectZeroPower() {
        val weather = listOf(
            MonthlyWeather("202504", 15.0, 3.5)
        )

        assertThrows(IllegalArgumentException::class.java) {
            SolarCalculator.calculateMonthlyProduction(
                weatherData = weather,
                installedPowerKwp = 0.0
            )
        }
    }

    @Test
    fun calculateMonthlyProduction_shouldRejectInvalidPerformanceRatio() {
        val weather = listOf(
            MonthlyWeather("202504", 15.0, 3.5)
        )

        assertThrows(IllegalArgumentException::class.java) {
            SolarCalculator.calculateMonthlyProduction(
                weatherData = weather,
                installedPowerKwp = 3.0,
                performanceRatio = 1.5
            )
        }
    }

    @Test
    fun calculateAnnualProduction_shouldRejectEmptyData() {
        assertThrows(IllegalArgumentException::class.java) {
            SolarCalculator.calculateAnnualProduction(
                weatherData = emptyList(),
                installedPowerKwp = 3.0
            )
        }
    }
}
