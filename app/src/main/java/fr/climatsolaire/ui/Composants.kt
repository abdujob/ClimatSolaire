package fr.climatsolaire.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.climatsolaire.ui.theme.CouleursApp

/** Carte blanche à bord fin qui regroupe un résultat (le style des maquettes). */
@Composable
fun CarteResultat(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CouleursApp.Bordure),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = contenu)
    }
}

/** Petite case grise « libellé + valeur » (ex. Jour le plus actif · 12 août). */
@Composable
fun CaseStat(libelle: String, valeur: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .border(1.dp, CouleursApp.Bordure, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(libelle, style = MaterialTheme.typography.labelMedium, color = CouleursApp.TexteSecondaire)
        Text(valeur, style = MaterialTheme.typography.titleMedium)
    }
}

/** Ligne « Source : … » en petit, sous chaque écran. */
@Composable
fun TexteSource(texte: String) {
    Text(texte, style = MaterialTheme.typography.labelMedium, color = CouleursApp.TexteSecondaire)
}
