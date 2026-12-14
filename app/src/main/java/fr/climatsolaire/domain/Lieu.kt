package fr.climatsolaire.domain

import kotlinx.serialization.Serializable

/** Lieu choisi par l'utilisateur, partagé par les 4 questions. */
@Serializable
data class Lieu(
    val nom: String,
    val latitude: Double,
    val longitude: Double,
)
