package fr.climatsolaire

import fr.climatsolaire.data.remote.ResultatNominatim
import fr.climatsolaire.data.remote.versLieu
import fr.climatsolaire.domain.ConversionSolaire
import fr.climatsolaire.domain.Lieu
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class LieuEtConversionTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `lecture d une reponse Nominatim enregistree`() {
        val reponse = """
            [{"place_id":1,"lat":"47.9027336","lon":"1.9086066","category":"boundary",
              "display_name":"Orléans, Loiret, Centre-Val de Loire, France métropolitaine, France"}]
        """.trimIndent()
        val lieux = json.decodeFromString<List<ResultatNominatim>>(reponse).map { it.versLieu() }
        assertEquals(1, lieux.size)
        assertEquals("Orléans", lieux[0].nom)
        assertEquals(47.9027336, lieux[0].latitude, 1e-9)
        assertEquals(1.9086066, lieux[0].longitude, 1e-9)
    }

    @Test
    fun `favoris aller retour en JSON`() {
        val favoris = listOf(Lieu("Orléans", 47.9, 1.9), Lieu("Dakar", 14.69, -17.44))
        val texte = Json.encodeToString(favoris)
        assertEquals(favoris, Json.decodeFromString<List<Lieu>>(texte))
    }

    @Test
    fun `15 m2 de panneaux donnent 3 kWc`() {
        assertEquals(3.0, ConversionSolaire.puissanceDepuisSurface(15.0), 1e-9)
    }
}
