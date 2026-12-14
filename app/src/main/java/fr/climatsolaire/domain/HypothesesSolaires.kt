package fr.climatsolaire.domain

/**
 * Valeurs de référence pour la Q3 (toutes modifiables par l'utilisateur dans l'écran).
 * Elles sont datées : à mettre à jour si les tarifs changent.
 */
object HypothesesSolaires {

    /**
     * Prix du kWh de secours (si le fichier CRE ne se télécharge pas) :
     * tarif Bleu option Base TTC, 6 kVA, grille du 1er août 2026 (open data CRE) = 20,01 c€/kWh.
     */
    const val PRIX_KWH_BASE_TTC = 0.2001

    /** Tarif de rachat du surplus injecté (arrêté tarifaire, installations ≤ 9 kWc), €/kWh. */
    const val TARIF_RACHAT_SURPLUS = 0.04

    /** Part de la production consommée sur place (sans batterie, ordre de grandeur courant). */
    const val TAUX_AUTOCONSOMMATION = 0.50

    /** Hausse annuelle supposée du prix de l'électricité. */
    const val HAUSSE_PRIX_ANNUELLE = 0.02

    /** Perte de production des panneaux chaque année (vieillissement). */
    const val DEGRADATION_ANNUELLE = 0.005

    /** Durée de vie considérée de l'installation, en années. */
    const val DUREE_VIE_ANNEES = 25

    /**
     * Prix d'une installation résidentielle posée, en € selon la puissance (kWc).
     * Ordre de grandeur 2026 : environ 2 500 €/kWc pour 3 kWc (sujet du projet),
     * moins cher par kWc quand l'installation grandit.
     */
    val PRIX_INSTALLATION = listOf(
        1.0 to 3_500.0,
        3.0 to 7_500.0,
        6.0 to 13_000.0,
        9.0 to 18_000.0,
    )
}
