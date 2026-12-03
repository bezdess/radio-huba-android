package audio.glinki.fmradio.ui.countries

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class MapCountry(
    val iso: String,
    val name: String,
    val x: Float,
    val y: Float,
    val side: String = "",
    val ldx: Float = 0f,
    val ldy: Float = 0f,
)

@Serializable
data class MapDot(val x: Float, val y: Float)

@Serializable
data class WorldMapData(
    val width: Float,
    val height: Float,
    val land: List<MapDot>,
    val countries: List<MapCountry>,
) {
    companion object {
        fun load(context: Context): WorldMapData {
            val text = context.assets.open("world-map.json").bufferedReader().use { it.readText() }
            return Json.decodeFromString(text)
        }
    }
}
