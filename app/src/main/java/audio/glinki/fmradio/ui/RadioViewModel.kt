package audio.glinki.fmradio.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import audio.glinki.fmradio.data.PrefsRepository
import audio.glinki.fmradio.data.UserPrefs
import audio.glinki.fmradio.model.CountryCount
import audio.glinki.fmradio.model.Genre
import audio.glinki.fmradio.model.SortMode
import audio.glinki.fmradio.model.Station
import audio.glinki.fmradio.model.VolumeMath
import audio.glinki.fmradio.playback.PlaybackState
import audio.glinki.fmradio.playback.RadioService
import audio.glinki.fmradio.playback.RadioSession
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import audio.glinki.fmradio.radio.RadioBrowserClient
import audio.glinki.fmradio.ui.countries.WorldMapData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen { Player, Stations, Countries }

data class MeterFrame(
    val peakL: Float = 0f,
    val peakR: Float = 0f,
    val rmsL: Float = 0f,
    val rmsR: Float = 0f,
    val needle: Float = 0f,
    val waveL: FloatArray = FloatArray(0),
    val waveR: FloatArray = FloatArray(0),
)

data class RadioUiState(
    val screen: AppScreen = AppScreen.Player,
    val darkTheme: Boolean = true,
    val genre: Genre = Genre.Jazz,
    val countryCode: String = "",
    val countryName: String = "ALL COUNTRIES",
    val sort: SortMode = SortMode.Votes,
    val query: String = "",
    val stations: List<Station> = emptyList(),
    val countries: List<CountryCount> = emptyList(),
    val favorites: List<Station> = emptyList(),
    val loadingStations: Boolean = false,
    val loadingCountries: Boolean = false,
    val listError: String? = null,
    val hoveredCountry: String? = null,
    val playback: PlaybackState = PlaybackState(),
    val meters: MeterFrame = MeterFrame(),
    val sleepRemainingMs: Long? = null,
    val showSleepMenu: Boolean = false,
    val showSortMenu: Boolean = false,
)

class RadioViewModel(
    app: Application,
    private val prefs: PrefsRepository,
    private val api: RadioBrowserClient,
    val mapData: WorldMapData,
) : AndroidViewModel(app) {

    private val _ui = MutableStateFlow(RadioUiState())
    val ui: StateFlow<RadioUiState> = _ui.asStateFlow()

    private var searchJob: Job? = null
    private var bound = false
    private var service: RadioService? = null
    private var mediaControllerFuture: ListenableFuture<MediaController>? = null
    private var needle = 0f
    private val waveL = FloatArray(96)
    private val waveR = FloatArray(96)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val s = (binder as? RadioService.LocalBinder)?.service ?: RadioSession.get()
            service = s
            if (s != null) {
                viewModelScope.launch { s.state.collectLatest { pb -> _ui.update { it.copy(playback = pb) } } }
                // apply stored volume
                s.setVolume(_ui.value.playback.volume.let { if (it <= 0f) VolumeMath.defaultLinear() else it })
            }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
        }
    }

    init {
        startAndBind()
        viewModelScope.launch {
            prefs.prefs.collectLatest { p -> applyPrefs(p) }
        }
        viewModelScope.launch { loadCountries() }
        viewModelScope.launch { meterLoop() }
        viewModelScope.launch { sleepTick() }
        // initial search after prefs arrive is triggered in applyPrefs
    }

    private var prefsReady = false

    private fun applyPrefs(p: UserPrefs) {
        _ui.update {
            it.copy(
                darkTheme = p.darkTheme,
                genre = p.genre,
                countryCode = p.countryCode,
                countryName = countryDisplayName(p.countryCode, it.countries),
                sort = p.sort,
                favorites = p.favorites,
                playback = it.playback.copy(
                    station = it.playback.station ?: p.lastStation,
                    volume = p.volume,
                ),
            )
        }
        service?.setVolume(p.volume)
        if (!prefsReady) {
            prefsReady = true
            refreshStations()
        }
    }

    private fun startAndBind() {
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, RadioService::class.java)
        ctx.startService(intent)
        bound = ctx.bindService(
            Intent(ctx, RadioService::class.java).setAction(RadioService.ACTION_BIND_LOCAL),
            connection,
            Context.BIND_AUTO_CREATE,
        )
        // A MediaController is what Media3 uses to attach the session to the
        // notification pipeline (onGetSession → addSession). The service also
        // calls addSession itself; this is a second, official path.
        if (mediaControllerFuture == null) {
            val token = SessionToken(ctx, ComponentName(ctx, RadioService::class.java))
            mediaControllerFuture = MediaController.Builder(ctx, token).buildAsync()
        }
    }

    override fun onCleared() {
        mediaControllerFuture?.let { MediaController.releaseFuture(it) }
        mediaControllerFuture = null
        if (bound) {
            runCatching { getApplication<Application>().unbindService(connection) }
            bound = false
        }
        super.onCleared()
    }

    fun go(screen: AppScreen) {
        _ui.update { it.copy(screen = screen, showSleepMenu = false, showSortMenu = false) }
        if (screen == AppScreen.Countries && _ui.value.countries.isEmpty()) {
            viewModelScope.launch { loadCountries() }
        }
    }

    fun toggleTheme() {
        val dark = !_ui.value.darkTheme
        _ui.update { it.copy(darkTheme = dark) }
        viewModelScope.launch { prefs.setDarkTheme(dark) }
    }

    fun setGenre(genre: Genre) {
        _ui.update { it.copy(genre = genre, screen = AppScreen.Stations) }
        viewModelScope.launch { prefs.setGenre(genre) }
        refreshStations()
    }

    fun setCountry(code: String, name: String = countryDisplayName(code, _ui.value.countries)) {
        _ui.update { it.copy(countryCode = code, countryName = name, screen = AppScreen.Stations) }
        viewModelScope.launch { prefs.setCountry(code) }
        refreshStations()
    }

    fun setSort(sort: SortMode) {
        _ui.update { it.copy(sort = sort, showSortMenu = false) }
        viewModelScope.launch { prefs.setSort(sort) }
        refreshStations()
    }

    fun setQuery(q: String) {
        _ui.update { it.copy(query = q) }
        refreshStations(debounce = true)
    }

    fun hoverCountry(code: String?) {
        _ui.update { it.copy(hoveredCountry = code) }
    }

    fun toggleSortMenu() = _ui.update { it.copy(showSortMenu = !it.showSortMenu, showSleepMenu = false) }
    fun toggleSleepMenu() = _ui.update { it.copy(showSleepMenu = !it.showSleepMenu, showSortMenu = false) }
    fun dismissMenus() = _ui.update { it.copy(showSleepMenu = false, showSortMenu = false) }

    fun setVolume(linear: Float) {
        val v = linear.coerceIn(0f, 1f)
        service?.setVolume(v)
        _ui.update { it.copy(playback = it.playback.copy(volume = v)) }
        viewModelScope.launch { prefs.setVolume(v) }
    }

    fun toggleFav(station: Station? = null) {
        val station = station ?: currentStation() ?: return
        val favs = _ui.value.favorites.toMutableList()
        val idx = favs.indexOfFirst { it.uuid == station.uuid }
        if (idx >= 0) favs.removeAt(idx) else favs.add(0, station)
        _ui.update { it.copy(favorites = favs) }
        viewModelScope.launch { prefs.setFavorites(favs) }
        if (_ui.value.genre == Genre.Fav) refreshStations()
    }

    fun isFav(uuid: String): Boolean = _ui.value.favorites.any { it.uuid == uuid }

    fun play(station: Station) {
        _ui.update {
            it.copy(
                playback = it.playback.copy(station = station, icy = "", error = null, playing = true, buffering = true),
                screen = AppScreen.Player,
            )
        }
        viewModelScope.launch { prefs.setLastStation(station) }
        viewModelScope.launch {
            val resolved = runCatching { api.resolveUrl(station.uuid) }.getOrNull()
            val url = resolved?.ifBlank { null } ?: station.url
            val svc = awaitService()
            svc?.playStation(station, url) ?: run {
                _ui.update { it.copy(playback = it.playback.copy(error = "Player not ready", playing = false, buffering = false)) }
            }
        }
    }

    fun togglePlayStop() {
        val st = currentStation()
        val pb = _ui.value.playback
        if (pb.playing) {
            service?.togglePlayStop()
        } else if (st != null) {
            // restart if player has no item
            val svc = service
            if (svc?.state?.value?.station?.uuid == st.uuid && svc.state.value.resolvedUrl != null) {
                svc.togglePlayStop()
            } else {
                play(st)
            }
        }
    }

    fun playRandom() {
        viewModelScope.launch {
            val station = runCatching { api.randomStation() }.getOrNull()
            if (station == null) {
                _ui.update { it.copy(listError = "No random station") }
                return@launch
            }
            play(station)
        }
    }

    fun setSleep(minutes: Int) {
        _ui.update { it.copy(showSleepMenu = false) }
        service?.setSleepMinutes(minutes)
        if (minutes > 0) viewModelScope.launch { prefs.setLastSleepMinutes(minutes) }
    }

    fun currentStation(): Station? = _ui.value.playback.station

    fun refreshStations(debounce: Boolean = false) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounce) delay(280)
            val s = _ui.value
            if (s.genre == Genre.Fav) {
                val q = s.query.trim().lowercase()
                val list = s.favorites.filter { fav ->
                    q.isEmpty() || fav.name.lowercase().contains(q) || fav.tags.lowercase().contains(q)
                }.let { list ->
                    when (s.sort) {
                        SortMode.Name -> list.sortedBy { it.name.lowercase() }
                        SortMode.Bitrate -> list.sortedByDescending { it.bitrate }
                        SortMode.ClickTrend, SortMode.Votes -> list.sortedByDescending { it.votes }
                    }
                }.let { list ->
                    if (s.countryCode.isNotEmpty()) list.filter { it.countryCode.equals(s.countryCode, true) }
                    else list
                }
                _ui.update { it.copy(stations = list, loadingStations = false, listError = null) }
                return@launch
            }
            _ui.update { it.copy(loadingStations = true, listError = null) }
            val result = runCatching {
                api.searchGenre(
                    genre = s.genre,
                    countryCode = s.countryCode,
                    nameQuery = s.query.trim(),
                    order = s.sort.api,
                    limit = 250,
                )
            }
            _ui.update {
                result.fold(
                    onSuccess = { list -> it.copy(stations = list, loadingStations = false, listError = if (list.isEmpty()) "No stations" else null) },
                    onFailure = { e -> it.copy(loadingStations = false, listError = e.message ?: "Network error") },
                )
            }
        }
    }

    private suspend fun loadCountries() {
        _ui.update { it.copy(loadingCountries = true) }
        val names = mapData.countries.associate { it.iso to it.name }
        val result = runCatching { api.countries() }
        _ui.update { st ->
            result.fold(
                onSuccess = { list ->
                    val merged = list.map { c ->
                        val n = names[c.code] ?: c.name
                        c.copy(name = if (n.length == 2) c.name else n)
                    }
                    st.copy(
                        countries = merged,
                        loadingCountries = false,
                        countryName = countryDisplayName(st.countryCode, merged),
                    )
                },
                onFailure = { st.copy(loadingCountries = false) },
            )
        }
    }

    private suspend fun awaitService(): RadioService? {
        service?.let { return it }
        RadioSession.get()?.let {
            service = it
            return it
        }
        repeat(20) {
            delay(50)
            service?.let { return it }
            RadioSession.get()?.let { service = it; return it }
        }
        return service
    }

    private suspend fun meterLoop() {
        val decay = 0.88f
        while (true) {
            val svc = service ?: RadioSession.get()
            val playing = _ui.value.playback.playing && !(_ui.value.playback.buffering && (_ui.value.playback.let { !it.ready }))
            if (svc != null && _ui.value.playback.playing) {
                val m = svc.meter
                m.copyWave(waveL, waveR)
                val pL = m.peakL
                val pR = m.peakR
                val rL = m.rmsL
                val rR = m.rmsR
                val target = (maxOf(pL, pR) * 0.7f + maxOf(rL, rR) * 0.3f).coerceIn(0f, 1f)
                    .let { x -> x.toDouble().pow(0.7).toFloat() }
                needle = if (target >= needle) needle + (target - needle) * 0.45f else needle * 0.82f + target * 0.18f
                _ui.update {
                    it.copy(
                        meters = MeterFrame(
                            peakL = pL, peakR = pR, rmsL = rL, rmsR = rR,
                            needle = needle,
                            waveL = waveL.copyOf(),
                            waveR = waveR.copyOf(),
                        ),
                    )
                }
            } else {
                needle *= decay
                waveL.fill(0f); waveR.fill(0f)
                _ui.update {
                    it.copy(
                        meters = it.meters.copy(
                            peakL = it.meters.peakL * decay,
                            peakR = it.meters.peakR * decay,
                            rmsL = it.meters.rmsL * decay,
                            rmsR = it.meters.rmsR * decay,
                            needle = needle,
                            waveL = if (needle < 0.01f) FloatArray(0) else it.meters.waveL,
                            waveR = if (needle < 0.01f) FloatArray(0) else it.meters.waveR,
                        ),
                    )
                }
            }
            delay(33)
        }
    }

    private suspend fun sleepTick() {
        while (true) {
            val until = service?.state?.value?.sleepUntilElapsed ?: _ui.value.playback.sleepUntilElapsed
            val rem = until?.let { (it - SystemClock.elapsedRealtime()).coerceAtLeast(0) }
            _ui.update { it.copy(sleepRemainingMs = rem) }
            delay(500)
        }
    }

    private fun countryDisplayName(code: String, countries: List<CountryCount>): String {
        if (code.isBlank()) return "ALL COUNTRIES"
        return countries.firstOrNull { it.code.equals(code, true) }?.name?.uppercase()
            ?: mapData.countries.firstOrNull { it.iso.equals(code, true) }?.name?.uppercase()
            ?: code
    }

    private fun Double.pow(p: Double): Double = Math.pow(this, p)
}
