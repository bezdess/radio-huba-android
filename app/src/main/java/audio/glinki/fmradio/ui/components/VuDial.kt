package audio.glinki.fmradio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * VU arc copied from the plugin mockup (viewBox 400x150, hub at 200,132, r=108).
 * Needle 0..1 maps across the 135.8° arc.
 */
@Composable
fun VuDial(
    level: Float,
    ink: Color,
    rule: Color,
    soft: Color,
    accent: Color,
    paper: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.fillMaxWidth().aspectRatio(400f / 150f)) {
        val sx = size.width / 400f
        val sy = size.height / 150f
        fun X(v: Float) = v * sx
        fun Y(v: Float) = v * sy
        val cx = X(200f)
        val cy = Y(132f)
        val rMain = 108f * sx
        val rInner = 92f * sx
        // Screen-space angles: atan2(y-down). Left = -157.8°, right = -22.0°.
        val start = Math.toRadians(-157.8).toFloat()
        val sweep = Math.toRadians(135.8).toFloat()

        fun pt(r: Float, a: Float) = Offset(cx + r * cos(a), cy + r * sin(a))

        // Arcs
        drawArc(
            color = ink,
            startAngle = Math.toDegrees(start.toDouble()).toFloat(),
            sweepAngle = Math.toDegrees(sweep.toDouble()).toFloat(),
            useCenter = false,
            topLeft = Offset(cx - rMain, cy - rMain),
            size = Size(rMain * 2, rMain * 2),
            style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            color = rule,
            startAngle = Math.toDegrees(start.toDouble()).toFloat(),
            sweepAngle = Math.toDegrees(sweep.toDouble()).toFloat(),
            useCenter = false,
            topLeft = Offset(cx - rInner, cy - rInner),
            size = Size(rInner * 2, rInner * 2),
            style = Stroke(width = 0.8.dp.toPx()),
        )

        // Ticks: 35 like the mockup (18 major inc 2)
        val tickN = 35
        for (i in 0 until tickN) {
            val a = start + sweep * (i / (tickN - 1f))
            val major = i % 2 == 0
            val inner = if (major) rMain - 12f * sx else rMain - 6.5f * sx
            drawLine(
                color = if (major) ink else soft.copy(alpha = 0.7f),
                start = pt(if (major) rMain else rMain, a),
                end = pt(inner, a),
                strokeWidth = if (major) 1.dp.toPx() else 0.65.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        // Station dots along a slightly larger radius (mockup)
        val dots = listOf(0.04f, 0.12f, 0.26f, 0.40f, 0.48f, 0.60f, 0.70f, 0.80f, 0.90f, 0.97f)
        val sel = 0.40f
        val dotR = 12f * sx + rMain - 108f * sx // keep relative
        val rd = 108f * sx + 8f * sx
        // Use positions from the SVG scaled: we'll place on radius ~116
        val rDot = 116f * sx
        dots.forEach { f ->
            val a = start + sweep * f
            val hot = kotlin.math.abs(f - sel) < 0.001f
            drawCircle(
                color = if (hot) accent else soft,
                radius = if (hot) 2.2f * sx else 1.4f * sx,
                center = pt(rDot, a),
            )
        }

        val t = level.coerceIn(0f, 1f)
        val needleA = start + sweep * t
        val needleLen = 108f * sx + 4f * sx
        drawLine(
            color = accent,
            start = Offset(cx, cy),
            end = pt(needleLen, needleA),
            strokeWidth = 1.15.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(paper, 3.2f * sx, Offset(cx, cy), style = Stroke(1.15.dp.toPx()))
        drawCircle(accent, 3.2f * sx, Offset(cx, cy), style = Stroke(1.15.dp.toPx()))
        drawCircle(accent, 1.4f * sx, Offset(cx, cy))
    }
}
