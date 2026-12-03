package audio.glinki.fmradio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import audio.glinki.fmradio.ui.AppScreen
import audio.glinki.fmradio.ui.RadioViewModel
import audio.glinki.fmradio.ui.RadioViewModelFactory
import audio.glinki.fmradio.ui.countries.CountriesScreen
import audio.glinki.fmradio.ui.player.PlayerScreen
import audio.glinki.fmradio.ui.stations.StationsScreen
import audio.glinki.fmradio.ui.theme.FmRadioTheme

class MainActivity : ComponentActivity() {
    private val vm: RadioViewModel by viewModels {
        RadioViewModelFactory(application as FmRadioApp)
    }

    private val notifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* granted or not: playback still works, notification may be limited */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        maybeRequestNotifications()
        setContent {
            val state by vm.ui.collectAsStateWithLifecycle()
            FmRadioTheme(darkTheme = state.darkTheme, genre = state.genre) {
                BackHandler(enabled = state.screen != AppScreen.Player) {
                    when (state.screen) {
                        AppScreen.Countries -> vm.go(AppScreen.Stations)
                        else -> vm.go(AppScreen.Player)
                    }
                }
                AppRoot(vm)
            }
        }
    }

    private fun maybeRequestNotifications() {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun AppRoot(vm: RadioViewModel) {
    val state by vm.ui.collectAsStateWithLifecycle()
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        when (state.screen) {
            AppScreen.Player -> PlayerScreen(
                state = state,
                fav = state.playback.station?.let { vm.isFav(it.uuid) } ?: false,
                onToggleTheme = vm::toggleTheme,
                onSleepMenu = vm::toggleSleepMenu,
                onSleep = vm::setSleep,
                onDismissMenus = vm::dismissMenus,
                onTogglePlay = vm::togglePlayStop,
                onToggleFav = { vm.toggleFav() },
                onVolume = vm::setVolume,
                onOpenStations = { vm.go(AppScreen.Stations) },
                onOpenCountries = { vm.go(AppScreen.Countries) },
                onRandom = vm::playRandom,
            )
            AppScreen.Stations -> StationsScreen(
                state = state,
                isFav = vm::isFav,
                onToggleTheme = vm::toggleTheme,
                onSleepMenu = vm::toggleSleepMenu,
                onSleep = vm::setSleep,
                onDismissMenus = vm::dismissMenus,
                onGenre = vm::setGenre,
                onQuery = vm::setQuery,
                onOpenCountries = { vm.go(AppScreen.Countries) },
                onToggleSort = vm::toggleSortMenu,
                onSort = vm::setSort,
                onPlay = vm::play,
                onToggleFav = vm::toggleFav,
                onOpenPlayer = { vm.go(AppScreen.Player) },
                onTogglePlay = vm::togglePlayStop,
            )
            AppScreen.Countries -> CountriesScreen(
                state = state,
                map = vm.mapData,
                onToggleTheme = vm::toggleTheme,
                onSleepMenu = vm::toggleSleepMenu,
                onSleep = vm::setSleep,
                onDismissMenus = vm::dismissMenus,
                onHover = vm::hoverCountry,
                onSelect = { code, name -> vm.setCountry(code, name) },
                onClose = { vm.go(AppScreen.Stations) },
            )
        }
    }
}
