package fr.climatsolaire

import fr.climatsolaire.domain.CalculRechauffement
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculRechauffementTest {

    // Données comme renvoyées par NASA POWER : des mois (01..12) + la moyenne annuelle (13)
    private val t2m = mapOf(
        "198101" to 3.0, "198113" to 10.0,
        "198201" to 4.0, "198213" to 10.5,
        "198301" to 5.0, "198313" to 11.0,
        "198413" to -999.0, // valeur manquante : doit être ignorée
    )

    @Test
    fun `garde seulement les moyennes annuelles valides`() {
        val annees = CalculRechauffement.moyennesAnnuelles(t2m)
        assertEquals(mapOf(1981 to 10.0, 1982 to 10.5, 1983 to 11.0), annees)
    }

    @Test
    fun `pente et rechauffement total`() {
        val r = CalculRechauffement.calculer(t2m)
        assertEquals(0.5, r.pente, 1e-9)              // +0,5 °C par an
        assertEquals(1.0, r.rechauffementTotal, 1e-9) // 0,5 × (1983 - 1981)
        assertEquals(1981, r.anneeDebut)
        assertEquals(1983, r.anneeFin)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `erreur si moins de deux annees`() {
        CalculRechauffement.calculer(mapOf("198113" to 10.0))
    }
}
