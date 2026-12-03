package audio.glinki.fmradio.shots

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import audio.glinki.fmradio.ui.MeterFrame
import androidx.compose.runtime.Composable
import audio.glinki.fmradio.model.*
import audio.glinki.fmradio.playback.PlaybackState
import audio.glinki.fmradio.ui.AppScreen
import audio.glinki.fmradio.ui.RadioUiState
import audio.glinki.fmradio.ui.countries.CountriesScreen
import audio.glinki.fmradio.ui.countries.WorldMapData
import audio.glinki.fmradio.ui.player.PlayerScreen
import audio.glinki.fmradio.ui.stations.StationsScreen
import audio.glinki.fmradio.ui.theme.FmRadioTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.PI
import kotlin.math.sin

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ShotsTest {
    @get:Rule val rule = createComposeRule()

    private val somaGs = Station("1", "SomaFM Groove Salad", "The United States Of America", "US",
        "ambient,downtempo,electronic,chillout", "MP3", "", "", 128, 0, 5200, "https://somafm.com")
    private val stations = listOf(
        somaGs,
        Station("2", "SomaFM Deep Space One", "The United States Of America", "US", "ambient,space,electronic", "MP3", "", "", 128, 0, 3100, "https://somafm.com"),
        Station("3", "Radio Paradise (320k)", "The United States Of America", "US", "eclectic,rock,electronic", "FLAC", "", "", 320, 0, 2900, ""),
        Station("4", "Nightwave Plaza", "Japan", "JP", "synthwave,vaporwave,electronic", "MP3", "", "", 192, 0, 1800, ""),
        Station("5", "NTS Radio 1", "United Kingdom", "GB", "electronic,experimental,club", "AAC", "", "", 128, 0, 1500, ""),
        Station("6", "FIP", "France", "FR", "eclectic,jazz,electronic", "AAC", "", "", 128, 0, 1200, ""),
        Station("7", "Radio 1 Techno", "Germany", "DE", "techno,electronic", "MP3", "", "", 192, 0, 900, ""),
        Station("8", "Lounge FM", "Austria", "AT", "lounge,chillout,electronic", "MP3", "", "", 128, 0, 700, ""),
        Station("9", "Ibiza Global Radio", "Spain", "ES", "house,electronic,dance", "AAC", "", "", 128, 0, 600, ""),
    )
    private val countries = listOf(
        CountryCount("US", "The United States Of America", 7183), CountryCount("DE", "Germany", 5643),
        CountryCount("FR", "France", 2816), CountryCount("RU", "Russia", 2476), CountryCount("GB", "The United Kingdom", 1968),
        CountryCount("CN", "China", 1960), CountryCount("GR", "Greece", 1519), CountryCount("AU", "Australia", 1419),
        CountryCount("IT", "Italy", 1399), CountryCount("ES", "Spain", 1200),
    )

    private fun wave(phase: Float) = FloatArray(96) { i -> (0.55f * sin(i * 2 * PI / 24 + phase) * (0.5f + 0.5f * sin(i * 2 * PI / 96 + 1.0))).toFloat() }
    private val meters = MeterFrame(peakL = 0.62f, peakR = 0.55f, rmsL = 0.45f, rmsR = 0.40f, needle = 0.58f, waveL = wave(0f), waveR = wave(1.7f))

    private fun base(dark: Boolean, genre: Genre = Genre.Electronic) = RadioUiState(
        darkTheme = dark, genre = genre, stations = stations, countries = countries,
        favorites = listOf(somaGs, stations[2]), meters = meters,
        playback = PlaybackState(station = somaGs, playing = true, ready = true, icy = "Boards of Canada - Dayvan Cobra", volume = 0.5f),
    )

    private fun shot(name: String, dark: Boolean, genre: Genre, content: @androidx.compose.runtime.Composable (RadioUiState) -> Unit, st: RadioUiState = base(dark, genre)) {
        rule.setContent { FmRadioTheme(darkTheme = dark, genre = genre) { content(st) } }
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("build/shots/$name.png")
    }

    @Composable private fun player(st: RadioUiState) = PlayerScreen(st, true, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    @Composable private fun list(st: RadioUiState) = StationsScreen(st, { it == "1" || it == "3" }, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})

    @Test fun playerDark() = shot("player-dark", true, Genre.Electronic, { player(it) })
    @Test fun playerLight() = shot("player-light", false, Genre.Electronic, { player(it) })
    @Test fun stationsDark() = shot("stations-dark", true, Genre.Electronic, { list(it) })
    @Test fun countriesDark() {
        val map = WorldMapData.load(ApplicationProvider.getApplicationContext())
        shot("countries-dark", true, Genre.Electronic, { CountriesScreen(it, map, {}, {}, {}, {}, {}, { _, _ -> }, {}) }, base(true, Genre.Electronic).copy(screen = AppScreen.Countries, hoveredCountry = "DE"))
    }
    @Test fun stationsLight() = shot("stations-light", false, Genre.Jazz, { list(it) })
}
