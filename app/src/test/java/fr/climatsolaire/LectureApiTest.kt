package fr.climatsolaire

import fr.climatsolaire.data.remote.FirmsCsv
import fr.climatsolaire.data.remote.PowerResponse
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Lecture des réponses des API à partir de réponses enregistrées (pas d'appel réseau). */
class LectureApiTest {

    @Test
    fun `lecture du JSON NASA POWER`() {
        val json = """
            {"type":"Feature","properties":{"parameter":{"T2M":{"198101":3.2,"198113":11.4}}},
             "header":{"title":"NASA/POWER"}}
        """.trimIndent()
        val reponse = Json { ignoreUnknownKeys = true }.decodeFromString<PowerResponse>(json)
        assertEquals(11.4, reponse.properties.parameter["T2M"]!!["198113"]!!, 1e-9)
    }

    @Test
    fun `lecture du CSV FIRMS`() {
        val csv = """
            latitude,longitude,bright_ti4,scan,track,acq_date,acq_time,satellite,instrument,confidence,version,bright_ti5,frp,daynight
            47.91,1.87,330.5,0.4,0.37,2026-07-14,1312,N,VIIRS,n,2.0NRT,290.1,5.2,D
            47.95,1.90,345.0,0.4,0.37,2026-07-15,0130,N,VIIRS,h,2.0NRT,295.3,12.8,N
        """.trimIndent()
        val d = FirmsCsv.lire(csv)
        assertEquals(2, d.size)
        assertEquals(47.91, d[0].latitude, 1e-9)
        assertEquals(LocalDate.of(2026, 7, 15), d[1].date)
        assertEquals(12.8, d[1].frp, 1e-9)
    }

    @Test
    fun `CSV vide donne aucune detection`() {
        val csv = "latitude,longitude,bright_ti4,acq_date,frp\n"
        assertEquals(0, FirmsCsv.lire(csv).size)
    }

    @Test(expected = IllegalStateException::class)
    fun `cle invalide donne une erreur`() {
        FirmsCsv.lire("Invalid MAP_KEY.")
    }
}
