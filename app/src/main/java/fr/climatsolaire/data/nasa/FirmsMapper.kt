
package fr.climatsolaire.data.nasa

object FirmsMapper {

    fun map(csv: String): List<FireHotspot> {
        val lines = csv
            .trim()
            .lines()

        if (lines.size <= 1) return emptyList()

        val headers = lines.first().split(",")
            .map { it.trim() }

        return lines.drop(1).mapNotNull { line ->
            val values = line.split(",")
                .map { it.trim() }

            if (values.size != headers.size) return@mapNotNull null

            val data = headers.zip(values).toMap()

            val latitude = data["latitude"]?.toDoubleOrNull()
                ?: return@mapNotNull null

            val longitude = data["longitude"]?.toDoubleOrNull()
                ?: return@mapNotNull null

            val brightness = data["bright_ti4"]?.toDoubleOrNull()
                ?: data["bright_ti5"]?.toDoubleOrNull()
                ?: return@mapNotNull null

            val date = data["acq_date"]
                ?: return@mapNotNull null

            val time = data["acq_time"]
                ?: return@mapNotNull null

            FireHotspot(
                latitude = latitude,
                longitude = longitude,
                brightness = brightness,
                acquisitionDate = date,
                acquisitionTime = time,
                satellite = data["satellite"].orEmpty(),
                confidence = data["confidence"].orEmpty(),
                frp = data["frp"]?.toDoubleOrNull() ?: 0.0
            )
        }
    }
}
