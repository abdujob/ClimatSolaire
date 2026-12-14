package fr.climatsolaire.ui.lieu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.carte.configurerCarte
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

/**
 * Carte OpenStreetMap : un appui long choisit le point touché.
 * MapEventsOverlay reçoit les gestes et nous donne les coordonnées (latitude, longitude) du doigt.
 */
@Composable
fun CarteChoixLieu(
    lieuActuel: Lieu?,
    onAppuiLong: (latitude: Double, longitude: Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Garde toujours la dernière version de la fonction (la carte, elle, n'est créée qu'une fois)
    val rappel by rememberUpdatedState(onAppuiLong)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            configurerCarte(context)
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(5.0)
                controller.setCenter(GeoPoint(46.6, 2.4)) // centre de la France

                val recepteur = object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false

                    override fun longPressHelper(p: GeoPoint?): Boolean {
                        if (p != null) rappel(p.latitude, p.longitude)
                        return true
                    }
                }
                overlays.add(MapEventsOverlay(recepteur))
            }
        },
        update = { carte ->
            // On enlève l'ancien marqueur et on met celui du lieu actuel
            carte.overlays.removeAll { it is Marker }
            if (lieuActuel != null) {
                val point = GeoPoint(lieuActuel.latitude, lieuActuel.longitude)
                val marqueur = Marker(carte)
                marqueur.position = point
                marqueur.title = lieuActuel.nom
                carte.overlays.add(marqueur)
                carte.controller.setCenter(point)
            }
            carte.invalidate()
        },
    )
}
