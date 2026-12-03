package audio.glinki.fmradio.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audio.glinki.fmradio.model.GenreCatalog
import audio.glinki.fmradio.model.VolumeMath
import audio.glinki.fmradio.model.formatIcy
import audio.glinki.fmradio.model.formatSleep
import audio.glinki.fmradio.model.techLine
import audio.glinki.fmradio.ui.RadioUiState
import audio.glinki.fmradio.ui.components.AppFooter
import audio.glinki.fmradio.ui.components.DiceIcon
import audio.glinki.fmradio.ui.components.AppHeader
import audio.glinki.fmradio.ui.components.LrMeters
import audio.glinki.fmradio.ui.components.Transport
import audio.glinki.fmradio.ui.components.VuDial
import audio.glinki.fmradio.ui.components.Waveform
import audio.glinki.fmradio.ui.theme.GaMono
import audio.glinki.fmradio.ui.theme.GaSans
import audio.glinki.fmradio.ui.theme.LocalPalette

@Composable
fun PlayerScreen(
    state: RadioUiState,
    fav: Boolean,
    onToggleTheme: () -> Unit,
    onSleepMenu: () -> Unit,
    onSleep: (Int) -> Unit,
    onDismissMenus: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleFav: () -> Unit,
    onVolume: (Float) -> Unit,
    onOpenStations: () -> Unit,
    onOpenCountries: () -> Unit,
    onRandom: () -> Unit,
) {
    val pal = LocalPalette.current
    val station = state.playback.station
    Column(
        Modifier
            .fillMaxSize()
            .background(pal.paper),
    ) {
        Box {
            AppHeader(
                darkTheme = state.darkTheme,
                sleepActive = state.sleepRemainingMs != null,
                onSleep = onSleepMenu,
                onToggleTheme = onToggleTheme,
            )
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 4.dp)) {
                DropdownMenu(expanded = state.showSleepMenu, onDismissRequest = onDismissMenus) {
                    listOf(0 to "Off", 15 to "15 min", 30 to "30 min", 45 to "45 min", 60 to "60 min", 90 to "90 min")
                        .forEach { (m, label) ->
                            DropdownMenuItem(text = { Text(label, fontFamily = GaSans, fontSize = 14.sp) }, onClick = { onSleep(m) })
                        }
                }
            }
        }
        // Filter line + RANDOM, both centered on the VU axis
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(44.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        state.genre.label,
                        color = pal.accent,
                        fontFamily = GaMono,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .clickable(onClick = onOpenStations)
                            .drawBehind {
                                val y = size.height + 4.dp.toPx()
                                drawLine(pal.accent, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                            }
                            .padding(bottom = 5.dp),
                    )
                    Text(
                        "  ·  ",
                        color = pal.soft,
                        fontFamily = GaMono,
                        fontSize = 11.sp,
                    )
                    Text(
                        state.countryName,
                        color = pal.ink,
                        fontFamily = GaMono,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier.clickable(onClick = onOpenCountries),
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(onClick = onRandom)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                DiceIcon(pal.accent, Modifier.size(12.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    "RANDOM",
                    color = pal.accent,
                    fontFamily = GaMono,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                )
            }
        }
        }

        // Tuner cluster, vertically centered in leftover space
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 24.dp)) {
                val onAir = state.playback.playing
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (onAir) pal.accent else pal.soft),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (onAir) "ON AIR" else "STANDBY",
                        color = if (onAir) pal.accent else pal.soft,
                        fontFamily = GaMono,
                        fontSize = 10.sp,
                        letterSpacing = 1.8.sp,
                    )
                }
                VuDial(
                    level = if (onAir) state.meters.needle else 0.08f,
                    ink = pal.ink,
                    rule = pal.rule,
                    soft = pal.soft,
                    accent = pal.accent,
                    paper = pal.paper,
                    modifier = Modifier
                        .width(380.dp)
                        .padding(top = 6.dp),
                )
                Text(
                    station?.name ?: "Select a station",
                    color = pal.ink,
                    fontFamily = GaSans,
                    fontSize = 24.sp,
                    letterSpacing = (-0.4).sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(300.dp).padding(top = 2.dp),
                )
                val sub = buildString {
                    val genreLabel = station?.let { GenreCatalog.primary(it).label } ?: state.genre.label
                    append(genreLabel)
                    val c = station?.country?.ifBlank { station.countryCode } ?: state.countryName
                    if (c.isNotBlank() && c != "ALL COUNTRIES") {
                        append("  ·  ")
                        append(c.uppercase())
                    }
                }
                Text(
                    sub,
                    color = pal.soft,
                    fontFamily = GaMono,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(top = 8.dp),
                    textAlign = TextAlign.Center,
                )
                val tech = station?.techLine().orEmpty()
                if (tech.isNotEmpty()) {
                    Text(
                        tech,
                        color = pal.soft,
                        fontFamily = GaMono,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(top = 5.dp),
                    )
                }
                val icy = formatIcy(state.playback.icy.ifBlank { null })
                Text(
                    icy,
                    color = if (icy == "…") pal.soft else pal.accent,
                    fontFamily = GaSans,
                    fontSize = 13.sp,
                    letterSpacing = (-0.1).sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(300.dp).padding(top = 8.dp),
                )
                Waveform(
                    left = state.meters.waveL,
                    right = state.meters.waveR,
                    accent = pal.accent,
                    ink = pal.ink,
                    modifier = Modifier.width(300.dp).padding(top = 18.dp),
                )
                Transport(
                    playing = state.playback.playing,
                    fav = fav,
                    volume = state.playback.volume.let { if (it <= 0f) VolumeMath.defaultLinear() else it },
                    onTogglePlay = onTogglePlay,
                    onToggleFav = onToggleFav,
                    onVolume = onVolume,
                    modifier = Modifier.padding(top = 26.dp),
                )
                LrMeters(
                    rmsL = state.meters.rmsL,
                    rmsR = state.meters.rmsR,
                    peakL = state.meters.peakL,
                    peakR = state.meters.peakR,
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
        }

        val mid = state.sleepRemainingMs?.let { "SLEEP  ${formatSleep(it)}" } ?: "INTERNET RADIO"
        AppFooter(mid = mid, midAccent = state.sleepRemainingMs != null)
    }
}

