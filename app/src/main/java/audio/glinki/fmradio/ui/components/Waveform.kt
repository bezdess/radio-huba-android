package audio.glinki.fmradio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun Waveform(
    left: FloatArray,
    right: FloatArray,
    accent: Color,
    ink: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.fillMaxWidth().height(52.dp)) {
        if (left.size < 2) return@Canvas
        val n = left.size
        val mid = size.height * 0.42f
        val midR = size.height * 0.72f
        val amp = size.height * 0.32f
        fun path(samples: FloatArray, y0: Float): Path {
            val p = Path()
            for (i in samples.indices) {
                val x = size.width * i / (n - 1).toFloat()
                val y = y0 - samples[i].coerceIn(-1f, 1f) * amp
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            return p
        }
        drawPath(path(left, mid), accent, style = Stroke(1.05.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (right.size >= 2) {
            drawPath(
                path(right, midR),
                ink.copy(alpha = 0.45f),
                style = Stroke(0.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}
