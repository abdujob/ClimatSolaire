package fr.climatsolaire.ui.favoris

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.LieuViewModel
import fr.climatsolaire.ui.QuestionScaffold
import java.util.Locale

/** Gestion des favoris : ajouter le lieu actuel, choisir un favori, en supprimer. */
@Composable
fun FavorisScreen(vm: LieuViewModel, onLieuChoisi: () -> Unit) {
    val favoris by vm.favoris.collectAsState()
    val lieuActuel by vm.lieu.collectAsState()

    QuestionScaffold(titre = "Mes favoris") {
        val actuel = lieuActuel
        if (actuel != null && actuel !in favoris) {
            Button(onClick = { vm.ajouterFavori(actuel) }, modifier = Modifier.fillMaxWidth()) {
                Text("Ajouter « ${actuel.nom} » aux favoris")
            }
        }

        if (favoris.isEmpty()) {
            Text("Aucun favori pour l'instant. Choisissez un lieu puis ajoutez-le ici (ou avec le cœur en haut).")
        }

        favoris.forEach { lieu: Lieu ->
            ListItem(
                headlineContent = { Text(lieu.nom) },
                supportingContent = { Text("%.4f, %.4f".format(Locale.US, lieu.latitude, lieu.longitude)) },
                leadingContent = { Icon(Icons.Filled.Place, contentDescription = null) },
                trailingContent = {
                    IconButton(onClick = { vm.supprimerFavori(lieu) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Supprimer ${lieu.nom}")
                    }
                },
                modifier = Modifier.clickable {
                    vm.choisir(lieu)
                    onLieuChoisi()
                },
            )
        }
    }
}
