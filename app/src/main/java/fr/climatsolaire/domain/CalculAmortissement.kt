package fr.climatsolaire.domain

import kotlin.math.pow

data class ResultatAmortissement(
    val gainPremiereAnnee: Double,     // € économisés + vendus la 1re année
    val anneesRetour: Int?,            // null si jamais amorti sur la durée de vie
    val gainsCumules: List<Double>,    // gain total cumulé à la fin de chaque année
    val cout: Double,
)

object CalculAmortissement {

    /**
     * Prix de l'installation pour une puissance donnée, par interpolation linéaire
     * entre les points du tableau de référence.
     * Exemple : 4,5 kWc est entre 3 kWc (7 500 €) et 6 kWc (13 000 €)
     *           -> 7 500 + (4,5 - 3) / (6 - 3) × (13 000 - 7 500) = 10 250 €
     */
    fun prixInstallation(
        puissanceKwc: Double,
        tableau: List<Pair<Double, Double>> = HypothesesSolaires.PRIX_INSTALLATION,
    ): Double {
        require(puissanceKwc > 0) { "La puissance doit être positive" }
        if (puissanceKwc <= tableau.first().first) {
            return tableau.first().second / tableau.first().first * puissanceKwc
        }
        if (puissanceKwc >= tableau.last().first) {
            return tableau.last().second / tableau.last().first * puissanceKwc
        }
        val (p1, prix1) = tableau.last { it.first <= puissanceKwc }
        val (p2, prix2) = tableau.first { it.first >= puissanceKwc }
        if (p1 == p2) return prix1
        return prix1 + (puissanceKwc - p1) / (p2 - p1) * (prix2 - prix1)
    }

    /**
     * Gain d'une année :
     *   - les kWh autoconsommés évitent d'acheter de l'électricité  -> × prix du kWh
     *   - les kWh injectés sur le réseau sont vendus                 -> × tarif de rachat
     *
     * Chaque année, la production baisse un peu (dégradation) et le prix du kWh monte un peu (hausse).
     * Le temps de retour est la première année où les gains cumulés dépassent le coût.
     */
    fun calculer(
        productionAnnuelleKwh: Double,
        cout: Double,
        tauxAutoconsommation: Double,
        prixKwh: Double,
        tarifRachat: Double,
        hausseAnnuellePrix: Double = HypothesesSolaires.HAUSSE_PRIX_ANNUELLE,
        degradationAnnuelle: Double = HypothesesSolaires.DEGRADATION_ANNUELLE,
        dureeAnnees: Int = HypothesesSolaires.DUREE_VIE_ANNEES,
    ): ResultatAmortissement {
        require(productionAnnuelleKwh > 0) { "La production doit être positive" }
        require(cout > 0) { "Le coût doit être positif" }
        require(tauxAutoconsommation in 0.0..1.0) { "Le taux d'autoconsommation doit être entre 0 et 100 %" }

        val gainsCumules = mutableListOf<Double>()
        var cumul = 0.0
        var anneesRetour: Int? = null

        for (annee in 1..dureeAnnees) {
            val production = productionAnnuelleKwh * (1 - degradationAnnuelle).pow(annee - 1)
            val prixCetteAnnee = prixKwh * (1 + hausseAnnuellePrix).pow(annee - 1)

            val gainAutoconso = production * tauxAutoconsommation * prixCetteAnnee
            val gainVente = production * (1 - tauxAutoconsommation) * tarifRachat
            cumul += gainAutoconso + gainVente
            gainsCumules.add(cumul)

            if (anneesRetour == null && cumul >= cout) anneesRetour = annee
        }

        return ResultatAmortissement(
            gainPremiereAnnee = gainsCumules.first(),
            anneesRetour = anneesRetour,
            gainsCumules = gainsCumules,
            cout = cout,
        )
    }
}
