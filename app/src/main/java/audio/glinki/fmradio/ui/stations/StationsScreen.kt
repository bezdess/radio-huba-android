package audio.glinki.fmradio.ui.stations

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audio.glinki.fmradio.model.Genre
import audio.glinki.fmradio.model.SortMode
import audio.glinki.fmradio.model.Station
import audio.glinki.fmradio.model.formatIcy
import audio.glinki.fmradio.model.formatSleep
import audio.glinki.fmradio.model.subtitle
import audio.glinki.fmradio.ui.RadioUiState
import audio.glinki.fmradio.ui.components.AppFooter
import audio.glinki.fmradio.ui.components.AppHeader
import audio.glinki.fmradio.ui.components.SearchIcon
import audio.glinki.fmradio.ui.components.StarIcon
import audio.glinki.fmradio.ui.components.StopSquare
import audio.glinki.fmradio.ui.components.PlayTriangle
import audio.glinki.fmradio.ui.theme.GaMono
import audio.glinki.fmradio.ui.theme.GaSans
import audio.glinki.fmradio.ui.theme.LocalPalette

@Composable
fun StationsScreen(
    state: RadioUiState,
    isFav: (String) -> Boolean,
    onToggleTheme: () -> Unit,
    onSleepMenu: () -> Unit,
    onSleep: (Int) -> Unit,
    onDismissMenus: () -> Unit,
    onGenre: (Genre) -> Unit,
    onQuery: (String) -> Unit,
    onOpenCountries: () -> Unit,
    onToggleSort: () -> Unit,
    onSort: (SortMode) -> Unit,
    onPlay: (Station) -> Unit,
    onToggleFav: (Station) -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
) {
    val pal = LocalPalette.current
    Column(Modifier.fillMaxSize().background(pal.paper)) {
        Box {
            AppHeader(state.darkTheme, state.sleepRemainingMs != null, onSleepMenu, onToggleTheme)
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 12.dp)) {
                DropdownMenu(expanded = state.showSleepMenu, onDismissRequest = onDismissMenus) {
                    listOf(0 to "Off", 15 to "15 min", 30 to "30 min", 45 to "45 min", 60 to "60 min", 90 to "90 min")
                        .forEach { (m, label) ->
                            DropdownMenuItem(text = { Text(label, fontFamily = GaSans, fontSize = 14.sp) }, onClick = { onSleep(m) })
                        }
                }
            }
        }
        // chips
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Genre.entries.forEach { g ->
                val on = g == state.genre
                Row(
                    Modifier
                        .clickable { onGenre(g) }
                        .then(
                            if (on) Modifier.drawBehind {
                                drawLine(pal.accent, Offset(0f, size.height - 2.dp.toPx()), Offset(size.width, size.height - 2.dp.toPx()), 1.dp.toPx())
                            } else Modifier
                        )
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (g == Genre.Fav) {
                        StarIcon(if (on) pal.accent else pal.soft, Modifier.size(9.dp), filled = false)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        g.label,
                        color = if (on) pal.accent else pal.soft,
                        fontFamily = GaMono,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }
        // search
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 24.dp)
                .drawBehind {
                    drawLine(pal.rule, Offset(0f, size.height - 1.dp.toPx()), Offset(size.width, size.height - 1.dp.toPx()), 1.dp.toPx())
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchIcon(pal.soft, Modifier.size(14.dp))
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = state.query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = pal.ink,
                    fontFamily = GaSans,
                    fontSize = 14.sp,
                ),
                cursorBrush = SolidColor(pal.accent),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (state.query.isEmpty()) {
                        Text("Search stations", color = pal.soft, fontFamily = GaSans, fontSize = 14.sp)
                    }
                    inner()
                },
            )
        }
        // filters
        Box(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 24.dp)
                .drawBehind {
                    drawLine(pal.rule, Offset(0f, size.height - 1.dp.toPx()), Offset(size.width, size.height - 1.dp.toPx()), 1.dp.toPx())
                },
        ) {
            Row(
                Modifier.align(Alignment.CenterStart).clickable(onClick = onOpenCountries),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("COUNTRY  ", color = pal.soft, fontFamily = GaMono, fontSize = 10.sp, letterSpacing = 1.sp)
                Text(state.countryName, color = pal.ink, fontFamily = GaMono, fontSize = 10.sp, letterSpacing = 1.sp)
                Text("  ▾", color = pal.soft, fontFamily = GaMono, fontSize = 8.sp)
            }
            Box(Modifier.align(Alignment.CenterEnd)) {
                Row(Modifier.clickable(onClick = onToggleSort), verticalAlignment = Alignment.CenterVertically) {
                    Text("SORT  ", color = pal.soft, fontFamily = GaMono, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(state.sort.label, color = pal.ink, fontFamily = GaMono, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text("  ▾", color = pal.soft, fontFamily = GaMono, fontSize = 8.sp)
                }
                DropdownMenu(expanded = state.showSortMenu, onDismissRequest = onDismissMenus) {
                    SortMode.entries.forEach { m ->
                        DropdownMenuItem(text = { Text(m.label, fontFamily = GaMono, fontSize = 12.sp) }, onClick = { onSort(m) })
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().height(28.dp).padding(horizontal = 24.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("STATIONS", color = pal.soft, fontFamily = GaMono, fontSize = 9.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(bottom = 6.dp))
            Text(if (state.loadingStations) "LOADING" else "LIVE", color = pal.soft, fontFamily = GaMono, fontSize = 9.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(bottom = 6.dp))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                if (state.listError != null && state.stations.isEmpty()) {
                    item {
                        Text(
                            state.listError,
                            color = pal.soft,
                            fontFamily = GaSans,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                }
                items(state.stations, key = { it.uuid }) { st ->
                    StationRow(
                        station = st,
                        selected = st.uuid == state.playback.station?.uuid,
                        fav = isFav(st.uuid),
                        onPlay = { onPlay(st) },
                        onFav = { onToggleFav(st) },
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
        // mini player
        val cur = state.playback.station
        if (cur != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .drawBehind { drawLine(pal.rule, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .border(1.15.dp, pal.ink, CircleShape)
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.playback.playing) StopSquare(pal.ink, Modifier.size(12.dp))
                    else PlayTriangle(pal.ink, Modifier.size(12.dp))
                }
                Column(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .clickable(onClick = onOpenPlayer),
                ) {
                    Text(cur.name, color = pal.ink, fontFamily = GaSans, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, letterSpacing = (-0.15).sp)
                    Text(
                        formatIcy(state.playback.icy.ifBlank { null }),
                        color = if (state.playback.icy.isBlank()) pal.soft else pal.accent,
                        fontFamily = GaSans,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Box(Modifier.size(40.dp).clickable { onToggleFav(cur) }, contentAlignment = Alignment.Center) {
                    StarIcon(if (isFav(cur.uuid)) pal.accent else pal.soft, Modifier.size(16.dp), filled = isFav(cur.uuid))
                }
            }
        }
        val mid = state.sleepRemainingMs?.let { "SLEEP  ${formatSleep(it)}" } ?: "INTERNET RADIO"
        AppFooter(mid, midAccent = state.sleepRemainingMs != null)
    }
}

@Composable
private fun StationRow(
    station: Station,
    selected: Boolean,
    fav: Boolean,
    onPlay: () -> Unit,
    onFav: () -> Unit,
) {
    val pal = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(pal.rule, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                if (selected) {
                    drawLine(pal.accent, Offset(0f, 10.dp.toPx()), Offset(0f, size.height - 10.dp.toPx()), 1.5.dp.toPx())
                }
            }
            .background(if (selected) pal.selBg else pal.paper)
            .clickable(onClick = onPlay)
            .padding(vertical = 10.dp)
            .padding(start = if (selected) 8.dp else 2.dp, end = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.size(20.dp).padding(top = 1.dp).clickable(onClick = onFav), contentAlignment = Alignment.Center) {
            StarIcon(if (fav) pal.accent else pal.soft, Modifier.size(11.dp), filled = fav)
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    station.name,
                    color = if (selected) pal.accent else pal.ink,
                    fontFamily = GaSans,
                    fontSize = 14.sp,
                    letterSpacing = (-0.15).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    station.countryCode,
                    color = pal.soft,
                    fontFamily = GaMono,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Text(
                station.subtitle(),
                color = pal.soft,
                fontFamily = GaMono,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}
