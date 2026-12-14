package fr.climatsolaire.data.nasa

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NasaPowerResponse(
    val type: String,
    val geometry: Geometry,
    val properties: Properties,
    val header: Header,
    val messages: List<String> = emptyList(),
    val parameters: Map<String, ParameterInfo>,
    val times: Times
)

@Serializable
data class Geometry(
    val type: String,
    val coordinates: List<Double>
)

@Serializable
data class Properties(
    val parameter: Map<String, Map<String, Double>>
)

@Serializable
data class Header(
    val title: String,
    val api: ApiInfo,
    val sources: List<String> = emptyList(),

    @SerialName("fill_value")
    val fillValue: Double = -999.0,

    @SerialName("time_standard")
    val timeStandard: String? = null,

    val range: String? = null,
    val start: String? = null,
    val end: String? = null
)

@Serializable
data class ApiInfo(
    val version: String,
    val name: String
)

@Serializable
data class ParameterInfo(
    val units: String,
    val longname: String
)

@Serializable
data class Times(
    val data: Double? = null,
    val process: Double? = null
)
