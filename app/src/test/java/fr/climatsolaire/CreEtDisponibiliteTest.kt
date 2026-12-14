package fr.climatsolaire

import fr.climatsolaire.data.remote.CreCsv
import fr.climatsolaire.data.remote.FirmsCsv
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CreEtDisponibiliteTest {

    // Extrait au format du fichier CRE : séparateur ";", virgule décimale, dates JJ/MM/AAAA
    private val csvCre = """
        DATE_DEBUT;DATE_FIN;P_SOUSCRITE;PART_FIXE_HT;PART_FIXE_TTC;PART_VARIABLE_HT;PART_VARIABLE_TTC
        01/02/2026;31/07/2026;6;10,5;15,47;0,1300;0,1952
        01/08/2026;;6;10,8;15,90;0,1340;0,2001
        01/08/2026;;9;13,4;19,99;0,1330;0,1985
    """.trimIndent()

    @Test
    fun `nombre avec une virgule`() {
        assertEquals(0.1952, CreCsv.lireNombre("0,1952")!!, 1e-9)
    }

    @Test
    fun `tarif en vigueur aujourd hui pour 6 kVA`() {
        val tarif = CreCsv.enVigueur(CreCsv.lire(csvCre), 6, LocalDate.of(2026, 12, 14))!!
        assertEquals(0.2001, tarif.prixKwhTtc, 1e-9)
        assertEquals(LocalDate.of(2026, 8, 1), tarif.debut)
    }

    @Test
    fun `tarif en vigueur a une date passee`() {
        val tarif = CreCsv.enVigueur(CreCsv.lire(csvCre), 6, LocalDate.of(2026, 3, 1))!!
        assertEquals(0.1952, tarif.prixKwhTtc, 1e-9)
    }

    @Test
    fun `disponibilite FIRMS derniere date de l archive`() {
        val csv = "data_id,min_date,max_date\nVIIRS_SNPP_NRT,2026-09-01,2026-12-13\nVIIRS_SNPP_SP,2012-01-20,2026-08-31"
        assertEquals(LocalDate.of(2026, 8, 31), FirmsCsv.derniereDate(csv, "VIIRS_SNPP_SP"))
        assertNull(FirmsCsv.derniereDate(csv, "MODIS_SP"))
    }
}
