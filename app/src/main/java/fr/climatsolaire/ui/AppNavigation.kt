package fr.climatsolaire.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.accueil.AccueilScreen
import fr.climatsolaire.ui.q1.RechauffementScreen
import fr.climatsolaire.ui.q2.ProductionScreen
import fr.climatsolaire.ui.q3.AmortissementScreen
import fr.climatsolaire.ui.q4.FeuxScreen

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    var lieu by remember { mutableStateOf(Lieu("Paris", 48.8566, 2.3522)) }
    val retour: () -> Unit = { nav.popBackStack() }

    NavHost(navController = nav, startDestination = "accueil") {
        composable("accueil") {
            AccueilScreen(
                lieu = lieu,
                onLieuChange = { lieu = it },
                onQuestion = { n -> nav.navigate("q$n") },
            )
        }
        composable("q1") { RechauffementScreen(lieu, onRetour = retour) }
        composable("q2") { ProductionScreen(lieu, onRetour = retour) }
        composable("q3") { AmortissementScreen(lieu, onRetour = retour) }
        composable("q4") { FeuxScreen(lieu, onRetour = retour) }
    }
}
