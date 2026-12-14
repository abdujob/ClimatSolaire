
package fr.climatsolaire.data.nasa

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Test

class NasaPowerServiceTest {

    private val service = NasaPowerService()

    @Test
    fun getMonthlyData_shouldRejectInvalidYearRange() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                service.getMonthlyData(
                    latitude = 48.85,
                    longitude = 2.35,
                    start = 2025,
                    end = 2020
                )
            }
        }
    }

    @Test
    fun getClimatologyData_shouldRejectInvalidLatitude() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                service.getClimatologyData(
                    latitude = 95.0,
                    longitude = 2.35
                )
            }
        }
    }

    @Test
    fun getClimatologyData_shouldRejectInvalidLongitude() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                service.getClimatologyData(
                    latitude = 48.85,
                    longitude = 190.0
                )
            }
        }
    }

    @Test
    fun getDailyData_shouldRejectInvalidDateFormat() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                service.getDailyData(
                    latitude = 48.85,
                    longitude = 2.35,
                    start = "202501",
                    end = "20250131"
                )
            }
        }
    }

    @Test
    fun getDailyData_shouldRejectInvalidDateRange() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                service.getDailyData(
                    latitude = 48.85,
                    longitude = 2.35,
                    start = "20250131",
                    end = "20250101"
                )
            }
        }
    }
}
