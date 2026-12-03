package audio.glinki.fmradio.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import audio.glinki.fmradio.model.Genre
import audio.glinki.fmradio.model.SortMode
import audio.glinki.fmradio.model.Station
import audio.glinki.fmradio.model.VolumeMath
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "fm_radio_prefs")

data class UserPrefs(
    val darkTheme: Boolean = true,
    val genre: Genre = Genre.Jazz,
    val countryCode: String = "",
    val sort: SortMode = SortMode.Votes,
    val volume: Float = VolumeMath.defaultLinear(),
    val lastStation: Station? = null,
    val favorites: List<Station> = emptyList(),
    val lastSleepMinutes: Int = 30,
)

class PrefsRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private object Keys {
        val dark = booleanPreferencesKey("dark_theme")
        val genre = stringPreferencesKey("genre")
        val country = stringPreferencesKey("country_code")
        val sort = stringPreferencesKey("sort")
        val volume = floatPreferencesKey("volume")
        val station = stringPreferencesKey("last_station")
        val favorites = stringPreferencesKey("favorites")
        val sleepMin = stringPreferencesKey("last_sleep_minutes")
    }

    val prefs: Flow<UserPrefs> = context.dataStore.data.map { p ->
        val station = p[Keys.station]?.let { runCatching { json.decodeFromString<Station>(it) }.getOrNull() }
        val favs = p[Keys.favorites]?.let {
            runCatching { json.decodeFromString<List<Station>>(it) }.getOrNull()
        } ?: emptyList()
        UserPrefs(
            darkTheme = p[Keys.dark] ?: true,
            genre = Genre.fromId(p[Keys.genre] ?: Genre.Jazz.id),
            countryCode = p[Keys.country] ?: "",
            sort = SortMode.fromApi(p[Keys.sort] ?: SortMode.Votes.api),
            volume = p[Keys.volume] ?: VolumeMath.defaultLinear(),
            lastStation = station,
            favorites = favs,
            lastSleepMinutes = p[Keys.sleepMin]?.toIntOrNull() ?: 30,
        )
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[Keys.dark] = dark }
    }

    suspend fun setGenre(genre: Genre) {
        context.dataStore.edit { it[Keys.genre] = genre.id }
    }

    suspend fun setCountry(code: String) {
        context.dataStore.edit { it[Keys.country] = code }
    }

    suspend fun setSort(sort: SortMode) {
        context.dataStore.edit { it[Keys.sort] = sort.api }
    }

    suspend fun setVolume(linear: Float) {
        context.dataStore.edit { it[Keys.volume] = linear.coerceIn(0f, 1f) }
    }

    suspend fun setLastStation(station: Station?) {
        context.dataStore.edit {
            if (station == null) it.remove(Keys.station)
            else it[Keys.station] = json.encodeToString(station)
        }
    }

    suspend fun setFavorites(list: List<Station>) {
        context.dataStore.edit { it[Keys.favorites] = json.encodeToString(list) }
    }

    suspend fun setLastSleepMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.sleepMin] = minutes.toString() }
    }
}
