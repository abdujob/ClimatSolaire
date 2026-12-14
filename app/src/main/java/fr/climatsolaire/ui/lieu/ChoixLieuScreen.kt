package fr.climatsolaire.ui.lieu

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.EtatRecherche
import fr.climatsolaire.ui.LieuViewModel
import fr.climatsolaire.ui.QuestionScaffold
import java.util.Locale

/** Choix du lieu : par une recherche de texte (Nominatim) ou par un appui long sur la carte. */
@Composable
fun ChoixLieuScreen(vm: LieuViewModel, onLieuChoisi: () -> Unit) {
    val recherche by vm.recherche.collectAsState()
    val lieuActuel by vm.lieu.collectAsState()
    val messagePosition by vm.messagePosition.collectAsState()
    var texte by remember { mutableStateOf("") }

    fun choisir(lieu: Lieu) {
        vm.choisir(lieu)
        onLieuChoisi()
    }

    // Demande d'autorisation de localisation (Android affiche sa propre fenêtre)
    val demandePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { reponses ->
        if (reponses.values.any { it }) {
            vm.utiliserMaPosition(onTrouve = onLieuChoisi)
        } else {
            vm.permissionRefusee()
        }
    }

    QuestionScaffold(titre = "Choisir un lieu") {
        // 0. Position de l'appareil (si l'utilisateur l'autorise)
        OutlinedButton(
            onClick = {
                demandePermission.launch(
                    arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Utiliser ma position") }
        messagePosition?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }

        // 1. Recherche par texte
        OutlinedTextField(
            value = texte,
            onValueChange = { texte = it },
            label = { Text("Adresse, ville ou pays") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { vm.rechercher(texte) }),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { vm.rechercher(texte) },
            enabled = texte.isNotBlank() && recherche !is EtatRecherche.Chargement,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Rechercher") }

        when (val e = recherche) {
            EtatRecherche.Attente -> {}
            EtatRecherche.Chargement -> CircularProgressIndicator()
            is EtatRecherche.Erreur -> {
                Text("Erreur : ${e.message}", color = MaterialTheme.colorScheme.error)
                Button(onClick = { vm.rechercher(texte) }) { Text("Réessayer") }
            }
            is EtatRecherche.Resultats -> {
                if (e.lieux.isEmpty()) Text("Aucun lieu trouvé.")
                // Si plusieurs lieux correspondent, l'utilisateur choisit dans la liste
                e.lieux.forEach { lieu ->
                    ListItem(
                        headlineContent = { Text(lieu.nom) },
                        supportingContent = {
                            Text("%.4f, %.4f".format(Locale.US, lieu.latitude, lieu.longitude))
                        },
                        leadingContent = { Icon(Icons.Filled.Place, contentDescription = null) },
                        modifier = Modifier.clickable { choisir(lieu) },
                    )
                }
            }
        }

        HorizontalDivider()

        // 2. Appui long sur la carte
        Text("Ou faites un appui long sur la carte :", style = MaterialTheme.typography.titleSmall)
        CarteChoixLieu(
            lieuActuel = lieuActuel,
            onAppuiLong = { lat, lon ->
                choisir(Lieu("Point %.3f, %.3f".format(Locale.US, lat, lon), lat, lon))
            },
            modifier = Modifier.fillMaxWidth().height(320.dp).clipToBounds(),
        )
        Text("© OpenStreetMap contributors · Recherche : Nominatim", style = MaterialTheme.typography.labelSmall)
    }
}
