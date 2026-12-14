package fr.climatsolaire

import fr.climatsolaire.domain.CalculAmortissement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculAmortissementTest {

    private val tableau = listOf(3.0 to 7_500.0, 6.0 to 13_000.0)

    @Test
    fun `interpolation entre deux points`() {
        assertEquals(10_250.0, CalculAmortissement.prixInstallation(4.5, tableau), 1e-6)
    }

    @Test
    fun `point exact du tableau`() {
        assertEquals(7_500.0, CalculAmortissement.prixInstallation(3.0, tableau), 1e-6)
    }

    @Test
    fun `sans hausse ni degradation retour simple`() {
        // 1000 kWh, 50 % autoconso à 0,20 € + 50 % vendus à 0,10 € = 100 + 50 = 150 €/an
        // coût 1500 € -> amorti au bout de 10 ans
        val r = CalculAmortissement.calculer(
            productionAnnuelleKwh = 1000.0, cout = 1500.0, tauxAutoconsommation = 0.5,
            prixKwh = 0.20, tarifRachat = 0.10, hausseAnnuellePrix = 0.0, degradationAnnuelle = 0.0,
            dureeAnnees = 25,
        )
        assertEquals(150.0, r.gainPremiereAnnee, 1e-9)
        assertEquals(10, r.anneesRetour)
    }

    @Test
    fun `jamais amorti`() {
        val r = CalculAmortissement.calculer(
            productionAnnuelleKwh = 100.0, cout = 100_000.0, tauxAutoconsommation = 0.5,
            prixKwh = 0.20, tarifRachat = 0.10, dureeAnnees = 25,
        )
        assertNull(r.anneesRetour)
    }
}
