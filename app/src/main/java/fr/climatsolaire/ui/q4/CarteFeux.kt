package fr.climatsolaire.ui.q4

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import fr.climatsolaire.domain.Detection
import fr.climatsolaire.domain.Lieu
import org.osmdroid.api.IGeoPoint
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.simplefastpoint.SimpleFastPointOverlay
import org.osmdroid.views.overlay.simplefastpoint.SimpleFastPointOverlayOptions
import org.osmdroid.views.overlay.simplefastpoint.SimplePointTheme

/**
 * Carte OpenStreetMap (osmdroid) avec un point rouge par détection.
 * osmdroid est une vue Android classique : on l'intègre dans Compose avec AndroidView.
 */
@Composable
fun CarteFeux(lieu: Lieu, detections: List<Detection>, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        // factory : création de la carte (une seule fois)
        factory = { context ->
            Configuration.getInstance().load(
                context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
            )
            // Politique d'OpenStreetMap : identifier l'application
            Configuration.getInstance().userAgentValue =
                "ClimatSolaire (github.com/abdujob/ClimatSolaire)"

            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(9.0)
            }
        },
        // update : appelé quand le lieu ou les détections changent
        update = { carte ->
            carte.overlays.clear()
            val centre = GeoPoint(lieu.latitude, lieu.longitude)
            carte.controller.setCenter(centre)

            // Marqueur du lieu choisi
            val marqueurLieu = Marker(carte)
            marqueurLieu.position = centre
            marqueurLieu.title = lieu.nom
            carte.overlays.add(marqueurLieu)

            // Les détections : points légers (SimpleFastPointOverlay) pour rester fluide avec des milliers de points
            if (detections.isNotEmpty()) {
                val points: List<IGeoPoint> = detections.map { GeoPoint(it.latitude, it.longitude) }
                val styleRouge = Paint().apply {
                    color = Color.RED
                    style = Paint.Style.FILL
                }
                val options = SimpleFastPointOverlayOptions.getDefaultStyle()
                    .setPointStyle(styleRouge)
                    .setRadius(6f)
                    .setAlgorithm(SimpleFastPointOverlayOptions.RenderingAlgorithm.MAXIMUM_OPTIMIZATION)
                carte.overlays.add(SimpleFastPointOverlay(SimplePointTheme(points, false), options))
            }
            carte.invalidate()
        },
    )
}
