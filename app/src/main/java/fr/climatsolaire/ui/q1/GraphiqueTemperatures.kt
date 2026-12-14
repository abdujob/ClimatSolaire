package fr.climatsolaire.ui.q1

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import fr.climatsolaire.domain.ResultatRechauffement
import fr.climatsolaire.ui.theme.CouleursApp

/**
 * Courbe des températures annuelles (bleu) + droite de tendance (rouge),
 * dessinées à la main avec un Canvas.
 */
@Composable
fun GraphiqueTemperatures(r: ResultatRechauffement) {
    val couleurCourbe = MaterialTheme.colorScheme.primary
    val couleurTendance = CouleursApp.Chaleur

    val annees = r.temperatures.keys.toList()
    val temperatures = r.temperatures.values.toList()
    val tMin = temperatures.min()
    val tMax = temperatures.max()
    val ecart = if (tMax > tMin) tMax - tMin else 1.0

    Column {
        Text("max %.1f °C".format(tMax), style = MaterialTheme.typography.labelSmall)

        Canvas(Modifier.fillMaxWidth().height(220.dp)) {
            // Transforme une année en position horizontale (x) et une température en position verticale (y)
            fun x(annee: Int) =
                (annee - annees.first()).toFloat() / (annees.last() - annees.first()) * size.width
            fun y(t: Double) =
                size.height - ((t - tMin) / ecart).toFloat() * size.height

            // 1. La courbe : un segment entre chaque année et la suivante
            for (i in 1 until annees.size) {
                drawLine(
                    color = couleurCourbe,
                    start = Offset(x(annees[i - 1]), y(temperatures[i - 1])),
                    end = Offset(x(annees[i]), y(temperatures[i])),
                    strokeWidth = 4f,
                )
            }

            // 2. La droite de tendance : passe par le point moyen, avec la pente calculée
            val anneeMoyenne = annees.average()
            val tMoyenne = temperatures.average()
            val tDebut = tMoyenne + r.pente * (annees.first() - anneeMoyenne)
            val tFin = tMoyenne + r.pente * (annees.last() - anneeMoyenne)
            drawLine(
                color = couleurTendance,
                start = Offset(0f, y(tDebut)),
                end = Offset(size.width, y(tFin)),
                strokeWidth = 3f,
            )
        }

        Text("min %.1f °C".format(tMin), style = MaterialTheme.typography.labelSmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${annees.first()}")
            Text("— températures", color = couleurCourbe, style = MaterialTheme.typography.labelSmall)
            Text("— tendance", color = couleurTendance, style = MaterialTheme.typography.labelSmall)
            Text("${annees.last()}")
        }
    }
}
