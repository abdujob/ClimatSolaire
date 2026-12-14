package fr.climatsolaire.ui.carte

import android.content.Context
import fr.climatsolaire.data.remote.RetrofitFactory
import org.osmdroid.config.Configuration

/** À appeler avant de créer une carte : politique OpenStreetMap = identifier l'application. */
fun configurerCarte(context: Context) {
    Configuration.getInstance().load(
        context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
    )
    Configuration.getInstance().userAgentValue = RetrofitFactory.USER_AGENT
}
