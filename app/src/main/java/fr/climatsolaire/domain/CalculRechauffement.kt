package fr.climatsolaire.domain

data class ResultatRechauffement(
    val temperatures: Map<Int, Double>, // année -> température moyenne
    val pente: Double,                  // °C par an
    val rechauffementTotal: Double,     // °C sur toute la période
    val anneeDebut: Int,
    val anneeFin: Int,
)

object CalculRechauffement {

    // Garde seulement les moyennes annuelles (mois "13") et enlève les valeurs manquantes (-999)
    fun moyennesAnnuelles(t2m: Map<String, Double>): Map<Int, Double> =
        t2m.filter { (cle, valeur) -> cle.substring(4) == "13" && valeur != -999.0 }
            .mapKeys { it.key.take(4).toInt() }
            .toSortedMap()

    fun calculer(t2m: Map<String, Double>): ResultatRechauffement {
        val temperatures = moyennesAnnuelles(t2m)
        require(temperatures.size >= 2) { "Pas assez de données" }

        val x = temperatures.keys.map { it.toDouble() } // les années
        val y = temperatures.values.toList()            // les températures
        val moyX = x.average()
        val moyY = y.average()

        // Régression linéaire (moindres carrés) : pente = covariance(x, y) / variance(x)
        val pente = x.indices.sumOf { (x[it] - moyX) * (y[it] - moyY) } /
                    x.indices.sumOf { (x[it] - moyX) * (x[it] - moyX) }

        val debut = temperatures.keys.first()
        val fin = temperatures.keys.last()
        return ResultatRechauffement(temperatures, pente, pente * (fin - debut), debut, fin)
    }
}
