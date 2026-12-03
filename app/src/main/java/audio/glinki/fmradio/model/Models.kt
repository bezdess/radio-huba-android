package audio.glinki.fmradio.model

import kotlin.math.pow

import kotlinx.serialization.Serializable

@Serializable
data class Station(
    val uuid: String,
    val name: String,
    val country: String = "",
    val countryCode: String = "",
    val tags: String = "",
    val codec: String = "",
    val favicon: String = "",
    val url: String = "",
    val bitrate: Int = 0,
    val hls: Int = 0,
    val votes: Int = 0,
    val homepage: String = "",
)

@Serializable
data class CountryCount(
    val code: String,
    val name: String,
    val count: Int,
)

enum class Genre(val id: String, val label: String, val tag: String) {
    // Display order of the chip row. Persist by `id`, never by ordinal,
    // so reordering here does not break saved preferences.
    Fav("fav", "FAV", ""),
    All("all", "ALL", ""),
    Jazz("jazz", "JAZZ", "jazz"),
    Pop("pop", "POP", "pop"),
    Rock("rock", "ROCK", "rock"),
    Electronic("electronic", "ELECTRONIC", "electronic"),
    Ambient("ambient", "AMBIENT", "ambient"),
    Classical("classical", "CLASSICAL", "classical"),
    Hiphop("hiphop", "HIP-HOP", "hiphop"),
    Metal("metal", "METAL", "metal"),
    Folk("folk", "FOLK", "folk"),
    World("world", "WORLD", "world"),
    Reggae("reggae", "REGGAE", "reggae"),
    Latin("latin", "LATIN", "latin"),
    Blues("blues", "BLUES", "blues"),
    Soul("soul", "SOUL", "soul"),
    Country("country", "COUNTRY", "country"),
    News("news", "NEWS", "news"),
    Talk("talk", "TALK", "talk");

    companion object {
        fun fromId(id: String): Genre = entries.firstOrNull { it.id == id } ?: Jazz
    }
}

enum class SortMode(val api: String, val label: String) {
    Votes("votes", "VOTES"),
    Name("name", "NAME"),
    Bitrate("bitrate", "BITRATE"),
    ClickTrend("clicktrend", "TREND");

    companion object {
        fun fromApi(v: String): SortMode = entries.firstOrNull { it.api == v } ?: Votes
    }
}

object VolumeMath {
    const val DEFAULT_DB = -6.0f
    const val MIN_DB = -48.0f
    const val MAX_DB = 0.0f

    fun linearToDb(linear: Float): Float {
        val l = linear.coerceIn(0f, 1f)
        if (l <= 1e-5f) return MIN_DB
        return (20f * kotlin.math.log10(l)).coerceIn(MIN_DB, MAX_DB)
    }

    fun dbToLinear(db: Float): Float {
        if (db <= MIN_DB + 0.01f) return 0f
        return 10f.pow(db / 20f).coerceIn(0f, 1f)
    }

    fun defaultLinear(): Float = dbToLinear(DEFAULT_DB)

    /** Fraction 0..1 around a 280° pot. */
    fun linearToFraction(linear: Float): Float {
        val db = linearToDb(linear)
        return ((db - MIN_DB) / (MAX_DB - MIN_DB)).coerceIn(0f, 1f)
    }

    fun fractionToLinear(fraction: Float): Float {
        val db = MIN_DB + (MAX_DB - MIN_DB) * fraction.coerceIn(0f, 1f)
        return dbToLinear(db)
    }

    fun formatDb(db: Float): String {
        if (db <= MIN_DB + 0.05f) return "−∞ dB"
        val v = kotlin.math.round(db * 10f) / 10f
        return when {
            v > -0.05f && v < 0.05f -> "0.0 dB"
            v < 0f -> "−" + oneDecimal(-v) + " dB"
            else -> "+" + oneDecimal(v) + " dB"
        }
    }

    fun oneDecimal(v: Float): String {
        val x = kotlin.math.round(v * 10f) / 10f
        val i = x.toInt()
        val frac = kotlin.math.round((x - i) * 10f).toInt()
        return "$i.$frac"
    }
}

fun formatIcy(title: String?): String {
    val t = title?.trim().orEmpty()
    return if (t.isEmpty()) "…" else t
}

fun formatSleep(remainingMs: Long): String {
    val total = (remainingMs / 1000L).coerceAtLeast(0)
    val m = total / 60
    val s = total % 60
    return "%d:%02d".format(m, s)
}

fun Station.subtitle(): String {
    val tag = tags.split(",").map { it.trim() }.firstOrNull { it.isNotEmpty() } ?: ""
    val br = if (bitrate > 0) "$bitrate kbps" else ""
    val codec = codec.ifBlank { if (hls != 0) "HLS" else "" }
    return listOf(tag, br, codec).filter { it.isNotEmpty() }.joinToString("  ·  ")
}

fun Station.techLine(): String {
    val br = if (bitrate > 0) "$bitrate KBPS" else ""
    val codec = codec.uppercase().ifBlank { if (hls != 0) "HLS" else "" }
    return listOf(br, codec).filter { it.isNotEmpty() }.joinToString("  ·  ")
}
