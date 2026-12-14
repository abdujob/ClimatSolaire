package fr.climatsolaire.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.climatsolaire.domain.Lieu

/** Affiche l'écran demandé si un lieu est choisi, sinon un message d'invitation. */
@Composable
fun AvecLieu(lieu: Lieu?, onChoisirLieu: () -> Unit, contenu: @Composable (Lieu) -> Unit) {
    if (lieu == null) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.Place, contentDescription = null)
            Text("Aucun lieu choisi", style = MaterialTheme.typography.titleLarge)
            Text("Choisissez une ville, une adresse ou un point sur la carte pour commencer.")
            Button(onClick = onChoisirLieu) { Text("Choisir un lieu") }
        }
    } else {
        contenu(lieu)
    }
}
