package fr.climatsolaire

import fr.climatsolaire.domain.CalculFeux
import fr.climatsolaire.domain.Detection
import fr.climatsolaire.domain.Periode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CalculFeuxTest {

    @Test
    fun `rectangle a l equateur donne 1 degre dans chaque direction`() {
        val r = CalculFeux.rectangleAutour(0.0, 0.0, 111.32)
        assertEquals(-1.0, r.ouest, 1e-6)
        assertEquals(-1.0, r.sud, 1e-6)
        assertEquals(1.0, r.est, 1e-6)
        assertEquals(1.0, r.nord, 1e-6)
    }

    @Test
    fun `rectangle a 60 degres la longitude s elargit`() {
        // cos(60°) = 0,5 : un degré de longitude ne fait plus que 55,66 km
        val r = CalculFeux.rectangleAutour(60.0, 0.0, 111.32)
        assertEquals(2.0, r.est, 1e-6)
        assertEquals(61.0, r.nord, 1e-6)
    }

    @Test
    fun `format FIRMS ouest sud est nord avec des points`() {
        val r = CalculFeux.rectangleAutour(0.0, 0.0, 111.32)
        assertEquals("-1.0000,-1.0000,1.0000,1.0000", r.pourFirms())
    }

    @Test
    fun `decoupage de 12 jours en 5 + 5 + 2`() {
        val p = CalculFeux.decouperPeriode(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 12))
        assertEquals(
            listOf(
                Periode(LocalDate.of(2026, 7, 1), 5),
                Periode(LocalDate.of(2026, 7, 6), 5),
                Periode(LocalDate.of(2026, 7, 11), 2),
            ),
            p,
        )
    }

    @Test
    fun `statistiques`() {
        val j1 = LocalDate.of(2026, 7, 1)
        val j2 = LocalDate.of(2026, 7, 2)
        val d = listOf(
            Detection(0.0, 0.0, j1, 3.0),
            Detection(0.0, 0.0, j2, 10.0),
            Detection(0.0, 0.0, j2, 7.5),
        )
        val s = CalculFeux.statistiques(d)
        assertEquals(3, s.nombre)
        assertEquals(j2, s.jourLePlusActif)
        assertEquals(2, s.detectionsCeJour)
        assertEquals(10.0, s.frpMax!!, 1e-9)
    }

    @Test
    fun `statistiques sans detection`() {
        val s = CalculFeux.statistiques(emptyList())
        assertEquals(0, s.nombre)
        assertNull(s.jourLePlusActif)
    }
}
