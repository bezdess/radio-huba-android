package audio.glinki.fmradio.ui.countries

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audio.glinki.fmradio.model.CountryCount
import audio.glinki.fmradio.model.formatSleep
import audio.glinki.fmradio.ui.RadioUiState
import audio.glinki.fmradio.ui.components.AppFooter
import audio.glinki.fmradio.ui.components.AppHeader
import audio.glinki.fmradio.ui.components.CloseIcon
import audio.glinki.fmradio.ui.theme.GaMono
import audio.glinki.fmradio.ui.theme.LocalPalette
import kotlin.math.hypot

@Composable
fun CountriesScreen(
    state: RadioUiState,
    map: WorldMapData,
    onToggleTheme: () -> Unit,
    onSleepMenu: () -> Unit,
    onSleep: (Int) -> Unit,
    onDismissMenus: () -> Unit,
    onHover: (String?) -> Unit,
    onSelect: (String, String) -> Unit,
    onClose: () -> Unit,
) {
    val pal = LocalPalette.current
    val hot = state.hoveredCountry ?: state.countryCode.ifBlank { null }
    Column(Modifier.fillMaxSize().background(pal.paper)) {
        AppHeader(state.darkTheme, state.sleepRemainingMs != null, onSleepMenu, onToggleTheme)
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 24.dp)
                .drawBehind {
                    drawLine(pal.rule, Offset(0f, size.height - 1.dp.toPx()), Offset(size.width, size.height - 1.dp.toPx()), 1.dp.toPx())
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("COUNTRY", color = pal.ink, fontFamily = GaMono, fontSize = 11.sp, letterSpacing = 1.2.sp)
                Text(
                    "STATION COUNTS  ·  EXAMPLES",
                    color = pal.soft,
                    fontFamily = GaMono,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Text(
                "ALL COUNTRIES",
                color = pal.soft,
                fontFamily = GaMono,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .clickable { onSelect("", "ALL COUNTRIES") }
                    .padding(horizontal = 8.dp),
            )
            Box(Modifier.size(36.dp).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                CloseIcon(pal.ink, Modifier.size(12.dp))
            }
        }
        WorldMapView(
            map = map,
            hotIso = hot,
            ink = pal.ink,
            soft = pal.soft,
            accent = pal.accent,
            modifier = Modifier
                .fillMaxWidth()
                .height(268.dp)
                .padding(start = 8.dp, end = 8.dp, top = 18.dp, bottom = 28.dp),
            onHover = onHover,
            onSelect = { iso ->
                val name = map.countries.firstOrNull { it.iso == iso }?.name
                    ?: state.countries.firstOrNull { it.code == iso }?.name
                    ?: iso
                onSelect(iso, name)
            },
        )
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .drawBehind {
                    drawLine(pal.rule, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
                },
        ) {
            val list = remember(state.countries) {
                listOf(CountryCount("", "All countries", 0)) + state.countries
            }
            val listState = rememberLazyListState()
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 6.dp)) {
                items(list, key = { it.code.ifEmpty { "ALL" } }) { c ->
                    val isHot = if (c.code.isEmpty()) hot == null && state.countryCode.isEmpty() && state.hoveredCountry == null
                    else c.code.equals(hot, true)
                    val isSel = if (c.code.isEmpty()) state.countryCode.isEmpty() && state.hoveredCountry == null
                    else c.code.equals(state.countryCode, true) && state.hoveredCountry == null
                    CountryRow(
                        name = c.name,
                        count = if (c.code.isEmpty()) "—" else "%,d".format(c.count),
                        hot = isHot && c.code.isNotEmpty(),
                        selected = isSel && c.code.isEmpty(),
                        onHover = { onHover(c.code.ifEmpty { null }) },
                        onSelect = { onSelect(c.code, if (c.code.isEmpty()) "ALL COUNTRIES" else c.name) },
                    )
                }
            }
        }
        val mid = state.sleepRemainingMs?.let { "SLEEP  ${formatSleep(it)}" } ?: "INTERNET RADIO"
        AppFooter(mid, midAccent = state.sleepRemainingMs != null)
    }
}

@Composable
private fun CountryRow(
    name: String,
    count: String,
    hot: Boolean,
    selected: Boolean,
    onHover: () -> Unit,
    onSelect: () -> Unit,
) {
    val pal = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(if (hot) pal.selBg else Color.Transparent)
            .clickable { onSelect() }
            .pointerInput(name) {
                detectTapGestures(
                    onPress = {
                        onHover()
                        tryAwaitRelease()
                    },
                    onTap = { onSelect() },
                )
            }
            .drawBehind {
                if (selected) {
                    drawLine(pal.ink.copy(alpha = 0.55f), Offset(0f, 10.dp.toPx()), Offset(0f, size.height - 10.dp.toPx()), 1.5.dp.toPx())
                }
            }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            name,
            color = if (hot) pal.accent else pal.ink,
            fontFamily = GaMono,
            fontSize = 12.sp,
            letterSpacing = 0.3.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            count,
            color = if (hot) pal.accent else pal.soft,
            fontFamily = GaMono,
            fontSize = 12.sp,
            letterSpacing = 0.2.sp,
        )
    }
}

@Composable
fun WorldMapView(
    map: WorldMapData,
    hotIso: String?,
    ink: Color,
    soft: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    onHover: (String?) -> Unit,
    onSelect: (String) -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val labeled = remember(map) { map.countries.filter { it.side.isNotEmpty() } }
    Canvas(
        modifier.pointerInput(map, hotIso) {
            detectTapGestures { pos ->
                val iso = hitCountry(map, size.width.toFloat(), size.height.toFloat(), pos.x, pos.y)
                if (iso != null) {
                    onHover(iso)
                    onSelect(iso)
                }
            }
        },
    ) {
        val sx = size.width / map.width
        val sy = size.height / map.height
        // keep aspect: fit
        val scale = minOf(sx, sy)
        val ox = (size.width - map.width * scale) / 2f
        val oy = (size.height - map.height * scale) / 2f
        fun X(x: Float) = ox + x * scale
        fun Y(y: Float) = oy + y * scale
        val landR = (0.85f * scale).coerceAtLeast(0.7f)
        for (d in map.land) {
            drawCircle(soft.copy(alpha = 0.42f), landR, Offset(X(d.x), Y(d.y)))
        }
        for (c in map.countries) {
            val hot = c.iso.equals(hotIso, true)
            val r = if (hot) 3.1f * scale else 1.5f * scale
            drawCircle(if (hot) accent else ink, r.coerceAtLeast(1.2f), Offset(X(c.x), Y(c.y)))
            if (hot) {
                drawCircle(
                    accent,
                    (6.2f * scale).coerceAtLeast(6f),
                    Offset(X(c.x), Y(c.y)),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.15.dp.toPx()),
                )
            }
        }
        for (c in labeled) {
            val hot = c.iso.equals(hotIso, true)
            val style = TextStyle(
                color = if (hot) accent else soft,
                fontSize = if (hot) 11.sp else 10.sp,
                letterSpacing = 0.3.sp,
                fontFamily = audio.glinki.fmradio.ui.theme.GaMono,
            )
            val layout = measurer.measure(c.name, style)
            val lx = X(c.x + c.ldx)
            val ly = Y(c.y + c.ldy)
            val x = if (c.side == "left") lx - layout.size.width else lx
            val y = ly - layout.size.height * 0.7f
            drawText(layout, topLeft = Offset(x, y))
        }
    }
}

fun hitCountry(map: WorldMapData, w: Float, h: Float, px: Float, py: Float): String? {
    val scale = minOf(w / map.width, h / map.height)
    val ox = (w - map.width * scale) / 2f
    val oy = (h - map.height * scale) / 2f
    val threshold = (14f * scale).coerceAtLeast(18f)
    var best: String? = null
    var bestD = threshold
    for (c in map.countries) {
        val x = ox + c.x * scale
        val y = oy + c.y * scale
        val d = hypot(px - x, py - y)
        if (d < bestD) {
            bestD = d
            best = c.iso
        }
    }
    return best
}
