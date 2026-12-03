package audio.glinki.fmradio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audio.glinki.fmradio.model.VolumeMath
import audio.glinki.fmradio.ui.theme.GaMono
import audio.glinki.fmradio.ui.theme.LocalPalette
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Transport(
    playing: Boolean,
    fav: Boolean,
    volume: Float,
    onTogglePlay: () -> Unit,
    onToggleFav: () -> Unit,
    onVolume: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pal = LocalPalette.current
    // 64 + 48 + 64 = 176, pair centered by parent
    Row(modifier, verticalAlignment = Alignment.Top) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(1.15.dp, pal.ink, CircleShape)
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center,
            ) {
                if (playing) StopSquare(pal.ink, Modifier.size(14.dp))
                else PlayTriangle(pal.ink, Modifier.size(14.dp))
            }
            Row(
                Modifier.height(12.dp).clickable(onClick = onToggleFav),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // spacer to match VOLUME line: 8.dp gap is applied below via padding
            }
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(12.dp).clickable(onClick = onToggleFav),
            ) {
                StarIcon(if (fav) pal.accent else pal.soft, Modifier.size(11.dp), filled = fav)
                Spacer(Modifier.width(4.dp))
                Text(
                    "FAV",
                    color = if (fav) pal.accent else pal.soft,
                    fontFamily = GaMono,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                )
            }
            Spacer(Modifier.height(4.dp))
            Spacer(Modifier.height(14.dp))
        }
        Spacer(Modifier.width(48.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
            VolumeKnob(volume = volume, onVolume = onVolume)
            Spacer(Modifier.height(8.dp))
            Text(
                "VOLUME",
                color = pal.soft,
                fontFamily = GaMono,
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier.height(12.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                VolumeMath.formatDb(VolumeMath.linearToDb(volume)),
                color = pal.soft,
                fontFamily = GaMono,
                fontSize = 11.sp,
                letterSpacing = 0.2.sp,
                modifier = Modifier.height(14.dp),
            )
        }
    }
}

@Composable
fun VolumeKnob(volume: Float, onVolume: (Float) -> Unit, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    val frac = VolumeMath.linearToFraction(volume)
    // 280° pot starting at 220°
    Box(
        modifier
            .size(64.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val v = change.position - c
                    // atan2, 0 at +x, clockwise in screen y-down is increasing downward.
                    val deg = Math.toDegrees(atan2(v.y, v.x).toDouble()).toFloat()
                    // convert so 220° is 0, sweeping 280° clockwise (CSS conic from 220)
                    var rel = deg - 220f
                    while (rel < 0) rel += 360f
                    while (rel >= 360f) rel -= 360f
                    if (rel <= 280f) {
                        onVolume(VolumeMath.fractionToLinear(rel / 280f))
                    } else if (rel < 320f) {
                        onVolume(VolumeMath.fractionToLinear(1f))
                    } else {
                        onVolume(0f)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(64.dp)) {
            val stroke = 1.15.dp.toPx()
            val r = size.minDimension / 2f - stroke / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            // background track 280° from 220
            val start = 220f
            drawArc(
                color = pal.rule,
                startAngle = start,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = StrokeCap.Butt),
            )
            val sweep = 280f * frac
            if (sweep > 0.5f) {
                drawArc(
                    color = pal.accent,
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = StrokeCap.Butt),
                )
            }
            // tick
            val tickAngle = Math.toRadians((start + sweep).toDouble())
            val inner = 10.dp.toPx()
            val outer = inner + 10.dp.toPx()
            // 0° in drawArc is +x, clockwise. tick from near rim inward
            val dir = Offset(cos(tickAngle).toFloat(), sin(tickAngle).toFloat())
            // Our tick in CSS was from the top of an inner inset rotated. Place a 10dp tick from r-2 inward.
            val t0 = c + dir * (r - 1.dp.toPx())
            val t1 = c + dir * (r - 11.dp.toPx())
            drawLine(pal.ink, t0, t1, 1.dp.toPx(), StrokeCap.Round)
        }
    }
}
