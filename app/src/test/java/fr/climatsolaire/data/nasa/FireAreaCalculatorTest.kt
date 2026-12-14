
package fr.climatsolaire.data.nasa

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.cos

class FireAreaCalculatorTest {

    @Test
    fun `calculate should return correct geographic area`() {

        val latitude = 47.902
        val longitude = 1.906
        val radius = 10.0

        val result = FireAreaCalculator.calculate(
            latitude,
            longitude,
            radius
        )

        val latitudeDelta = radius / 111.32
        val longitudeDelta =
            radius / (111.32 * cos(Math.toRadians(latitude)))

        assertEquals(
            longitude - longitudeDelta,
            result.west,
            0.0001
        )

        assertEquals(
            longitude + longitudeDelta,
            result.east,
            0.0001
        )

        assertEquals(
            latitude - latitudeDelta,
            result.south,
            0.0001
        )

        assertEquals(
            latitude + latitudeDelta,
            result.north,
            0.0001
        )
    }

    @Test
    fun `calculate should reject invalid latitude`() {

        assertThrows(IllegalArgumentException::class.java) {
            FireAreaCalculator.calculate(
                latitude = 95.0,
                longitude = 1.9,
                radiusKm = 10.0
            )
        }
    }

    @Test
    fun `calculate should reject invalid longitude`() {

        assertThrows(IllegalArgumentException::class.java) {
            FireAreaCalculator.calculate(
                latitude = 47.9,
                longitude = 200.0,
                radiusKm = 10.0
            )
        }
    }

    @Test
    fun `calculate should reject invalid radius`() {

        assertThrows(IllegalArgumentException::class.java) {
            FireAreaCalculator.calculate(
                latitude = 47.9,
                longitude = 1.9,
                radiusKm = 0.0
            )
        }
    }

    @Test
    fun `calculate should reject area crossing longitude boundary`() {

        assertThrows(IllegalArgumentException::class.java) {
            FireAreaCalculator.calculate(
                latitude = 0.0,
                longitude = 179.9,
                radiusKm = 50.0
            )
        }
    }
}
