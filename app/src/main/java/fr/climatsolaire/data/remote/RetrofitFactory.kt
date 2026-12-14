package fr.climatsolaire.data.remote

import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory

/** Fabrique commune de clients Retrofit (JSON + texte brut pour le CSV FIRMS). */
object RetrofitFactory {

    val json = Json { ignoreUnknownKeys = true }

    /** Identifie l'application auprès des services (obligatoire pour Nominatim). */
    const val USER_AGENT = "ClimatSolaire/1.0 (github.com/abdujob/ClimatSolaire)"

    private val client = OkHttpClient.Builder()
        .addInterceptor { chaine ->
            val requete = chaine.request().newBuilder().header("User-Agent", USER_AGENT).build()
            chaine.proceed(requete)
        }
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    fun create(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(ScalarsConverterFactory.create())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
