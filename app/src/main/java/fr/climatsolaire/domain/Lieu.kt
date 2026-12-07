package fr.climatsolaire.domain

/** Lieu choisi par l'utilisateur, partagé par les 4 questions. */
data class Lieu(
    val nom: String,
    val latitude: Double,
    val longitude: Double,
)
