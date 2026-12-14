package fr.climatsolaire.data.repository

import fr.climatsolaire.data.remote.CreApi
import fr.climatsolaire.data.remote.CreCsv
import fr.climatsolaire.domain.HypothesesSolaires

/** Prix du kWh retenu et d'où il vient (pour l'afficher à l'utilisateur). */
data class PrixKwh(val valeur: Double, val origine: String)

object TarifRepository {

    private var cache: PrixKwh? = null

    /**
     * Prix du kWh TTC, tarif Bleu option Base, 6 kVA (puissance la plus courante), en vigueur aujourd'hui,
     * lu dans le fichier de la CRE. Si le téléchargement échoue, on utilise la valeur de référence.
     */
    suspend fun prixKwhActuel(): PrixKwh {
        cache?.let { return it }
        val prix = try {
            val tarif = CreCsv.enVigueur(CreCsv.lire(CreApi.instance.optionBase()), puissanceKva = 6)
                ?: error("aucun tarif en vigueur")
            PrixKwh(tarif.prixKwhTtc, "CRE, tarif Base 6 kVA en vigueur depuis le ${tarif.debut}")
        } catch (e: Exception) {
            PrixKwh(HypothesesSolaires.PRIX_KWH_BASE_TTC, "valeur de référence (fichier CRE indisponible)")
        }
        cache = prix
        return prix
    }
}
