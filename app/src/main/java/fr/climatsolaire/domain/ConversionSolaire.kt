package fr.climatsolaire.domain

/**
 * Passage de la surface de panneaux (m²) à la puissance crête (kWc).
 * Un module courant a un rendement d'environ 20 % : sous 1 000 W/m² (conditions de test),
 * 1 m² produit 200 W crête, soit 0,20 kWc par m².
 * Exemple : 15 m² de panneaux -> 15 × 0,20 = 3 kWc.
 */
object ConversionSolaire {

    const val RENDEMENT_MODULE = 0.20 // kWc par m²

    fun puissanceDepuisSurface(surfaceM2: Double): Double {
        require(surfaceM2 > 0) { "La surface doit être positive" }
        return surfaceM2 * RENDEMENT_MODULE
    }
}
