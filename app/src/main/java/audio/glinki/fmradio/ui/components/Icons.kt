package audio.glinki.fmradio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadioMarkIcon(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    accent: Color = color,
) {
    // Variant 33 Dial, designed on a 108 unit canvas. Same 40.dp slot as before.
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 108f
        val stroke = Stroke(width = 7f * s, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
        val cx = 54f * s
        val cy = 54f * s
        val r = 32f * s
        val box = androidx.compose.ui.geometry.Size(r * 2f, r * 2f)
        val origin = Offset(cx - r, cy - r)
        // Open ring: 56° gap at 12 o'clock, butt caps. Angles: 0° = 3 o'clock, clockwise.
        drawArc(
            color = color,
            startAngle = 298f,
            sweepAngle = 304f,
            useCenter = false,
            topLeft = origin,
            size = box,
            style = stroke,
        )
        // Fuchsia (or palette accent) station index in the gap.
        drawArc(
            color = accent,
            startAngle = 258f,
            sweepAngle = 24f,
            useCenter = false,
            topLeft = origin,
            size = box,
            style = stroke,
        )
        fun chevron(yTop: Float, yBot: Float, halfW: Float, thick: Float) {
            val h = yBot - yTop
            val iw = halfW - thick * halfW / h
            val path = Path()
            path.moveTo((54f - halfW) * s, yBot * s)
            path.lineTo(54f * s, yTop * s)
            path.lineTo((54f + halfW) * s, yBot * s)
            path.lineTo((54f + iw) * s, yBot * s)
            path.lineTo(54f * s, (yTop + thick) * s)
            path.lineTo((54f - iw) * s, yBot * s)
            path.close()
            drawPath(path, color)
        }
        chevron(34f, 50f, 14f, 8f)
        chevron(54f, 74f, 22f, 9f)
    }
}

@Composable
fun SunIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier.size(size)) {
        val stroke = Stroke(1.25.dp.toPx(), cap = StrokeCap.Round)
        val c = Offset(size.toPx() / 2, size.toPx() / 2)
        val sc = this.size.minDimension / 16f
        drawCircle(color, 3f * sc, c, style = stroke)
        val rays = listOf(
            8f to 3f to (8f to 0.7f),
            8f to 13f to (8f to 15.3f),
            3f to 8f to (0.7f to 8f),
            13f to 8f to (15.3f to 8f),
            4.464f to 4.464f to (2.838f to 2.838f),
            11.536f to 11.536f to (13.162f to 13.162f),
            11.536f to 4.464f to (13.162f to 2.838f),
            4.464f to 11.536f to (2.838f to 13.162f),
        )
        // simpler: 8 rays
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val inner = 5f * sc
            val outer = 7.3f * sc
            drawLine(
                color,
                Offset(c.x + (cos(a) * inner).toFloat(), c.y + (sin(a) * inner).toFloat()),
                Offset(c.x + (cos(a) * outer).toFloat(), c.y + (sin(a) * outer).toFloat()),
                strokeWidth = 1.25.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun MoonIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 16f
        val stroke = Stroke(1.25.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Clean crescent, same stroke as SunIcon, same outer radius as TimerIcon,
        // bounding box centred on (8, 8) so it shares the timer's axis.
        val c1 = Offset(9.1889f * u, 8f * u)
        val r1 = 5.4f * u
        val c2 = Offset(11.3889f * u, 8f * u)
        val r2 = 4.55f * u
        val path = Path()
        path.moveTo(12.2111f * u, 12.4751f * u)
        path.arcTo(Rect(c1.x - r1, c1.y - r1, c1.x + r1, c1.y + r1), 55.9678f, 248.0644f, false)
        path.arcTo(Rect(c2.x - r2, c2.y - r2, c2.x + r2, c2.y + r2), -79.5898f, -200.8204f, false)
        path.close()
        drawPath(path, color, style = stroke)
    }
}

@Composable
fun TimerIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 16f
        val c = Offset(8f * s, 8f * s)
        drawCircle(color, 5.4f * s, c, style = Stroke(1.25.dp.toPx(), cap = StrokeCap.Round))
        drawLine(color, c, Offset(8f * s, 4.8f * s), 1.25.dp.toPx(), StrokeCap.Round)
        drawLine(color, c, Offset(11f * s, 9.2f * s), 1.25.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
fun StarIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 11.dp, filled: Boolean = false) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 11f
        val pts = listOf(
            5.5f to 1.15f, 6.62f to 3.55f, 9.25f to 3.86f, 7.3f to 5.64f, 7.82f to 8.25f,
            5.5f to 6.98f, 3.18f to 8.25f, 3.7f to 5.64f, 1.75f to 3.86f, 4.38f to 3.55f,
        )
        val path = Path()
        path.moveTo(pts[0].first * s, pts[0].second * s)
        pts.drop(1).forEach { path.lineTo(it.first * s, it.second * s) }
        path.close()
        if (filled) drawPath(path, color)
        else drawPath(path, color, style = Stroke(0.9f * s, join = StrokeJoin.Round, cap = StrokeCap.Round))
    }
}

@Composable
fun SearchIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 14.dp) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 12f
        drawCircle(color, 3.2f * s, Offset(5.2f * s, 5.2f * s), style = Stroke(1.1.dp.toPx(), cap = StrokeCap.Round))
        drawLine(color, Offset(7.6f * s, 7.6f * s), Offset(10.3f * s, 10.3f * s), 1.1.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
fun CloseIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 12.dp) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 12f
        val w = 1.25.dp.toPx()
        drawLine(color, Offset(2.2f * s, 2.2f * s), Offset(9.8f * s, 9.8f * s), w, StrokeCap.Round)
        drawLine(color, Offset(9.8f * s, 2.2f * s), Offset(2.2f * s, 9.8f * s), w, StrokeCap.Round)
    }
}

@Composable
fun PlayTriangle(color: Color, modifier: Modifier = Modifier, size: Dp = 14.dp) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val path = Path()
        // optically shift right
        path.moveTo(s * 0.32f, s * 0.22f)
        path.lineTo(s * 0.32f, s * 0.78f)
        path.lineTo(s * 0.82f, s * 0.50f)
        path.close()
        drawPath(path, color)
    }
}

@Composable
fun StopSquare(color: Color, modifier: Modifier = Modifier, size: Dp = 14.dp) {
    Canvas(modifier.size(size)) {
        val pad = this.size.minDimension * 0.21f
        drawRect(color, Offset(pad, pad), Size(this.size.minDimension - pad * 2, this.size.minDimension - pad * 2))
    }
}

@Composable
fun DiceIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 12.dp) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val u = s / 12f
        val stroke = 1.15f * u
        val r = 1.6f * u
        drawRoundRect(
            color = color,
            topLeft = Offset(1.4f * u, 1.4f * u),
            size = Size(9.2f * u, 9.2f * u),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
            style = Stroke(stroke),
        )
        val rad = 0.75f * u
        for (pt in listOf(
            Offset(4f * u, 4f * u),
            Offset(8f * u, 4f * u),
            Offset(6f * u, 6f * u),
            Offset(4f * u, 8f * u),
            Offset(8f * u, 8f * u),
        )) {
            drawCircle(color, rad, pt)
        }
    }
}

@Composable
fun WifiIcon(color: Color, modifier: Modifier = Modifier) { /* unused in app */ }

