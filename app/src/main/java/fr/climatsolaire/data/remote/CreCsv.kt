package fr.climatsolaire.data.remote

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Une ligne du fichier CRE : un prix du kWh TTC valable à partir d'une date, pour une puissance (kVA). */
data class TarifCre(val debut: LocalDate, val fin: LocalDate?, val puissanceKva: Int, val prixKwhTtc: Double)

/**
 * Lecture du CSV de la CRE (option Base). Colonnes utilisées :
 *   DATE_DEBUT ; DATE_FIN ; P_SOUSCRITE ; ... ; PART_VARIABLE_TTC
 * Pièges : séparateur « ; », nombres avec une virgule (« 0,1952 »), dates « 01/08/2026 ».
 * On repère les colonnes par leur nom et on accepte les deux formats possibles.
 */
object CreCsv {

    fun lire(csv: String): List<TarifCre> {
        val lignes = csv.lines().filter { it.isNotBlank() }
        if (lignes.isEmpty()) return emptyList()

        val separateur = if (lignes.first().contains(';')) ';' else ','
        val entete = lignes.first().removePrefix("﻿").split(separateur).map { it.trim().uppercase() }
        val iDebut = entete.indexOf("DATE_DEBUT")
        val iFin = entete.indexOf("DATE_FIN")
        val iPuissance = entete.indexOf("P_SOUSCRITE")
        val iPrix = entete.indexOf("PART_VARIABLE_TTC")
        if (iDebut < 0 || iPuissance < 0 || iPrix < 0) {
            throw IllegalStateException("Format du fichier CRE inattendu")
        }

        return lignes.drop(1).mapNotNull { ligne ->
            val c = ligne.split(separateur).map { it.trim() }
            try {
                TarifCre(
                    debut = lireDate(c[iDebut]) ?: return@mapNotNull null,
                    fin = c.getOrNull(iFin)?.let { lireDate(it) },
                    puissanceKva = c[iPuissance].toDouble().toInt(),
                    prixKwhTtc = lireNombre(c[iPrix]) ?: return@mapNotNull null,
                )
            } catch (e: Exception) {
                null // ligne incomplète : ignorée
            }
        }
    }

    /** Tarif en vigueur à une date : la ligne de la bonne puissance qui a commencé le plus récemment. */
    fun enVigueur(tarifs: List<TarifCre>, puissanceKva: Int, date: LocalDate = LocalDate.now()): TarifCre? =
        tarifs
            .filter { it.puissanceKva == puissanceKva && !it.debut.isAfter(date) }
            .filter { it.fin == null || !it.fin.isBefore(date) }
            .maxByOrNull { it.debut }

    /** "0,1952" et "0.1952" -> 0.1952 ("0,1952".toDouble() planterait). */
    fun lireNombre(texte: String): Double? = texte.trim().replace(',', '.').toDoubleOrNull()

    private fun lireDate(texte: String): LocalDate? {
        val t = texte.trim()
        if (t.isEmpty()) return null
        return try {
            if (t.contains('/')) LocalDate.parse(t, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            else LocalDate.parse(t.take(10))
        } catch (e: Exception) {
            null
        }
    }
}
