package audio.glinki.fmradio.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audio.glinki.fmradio.ui.theme.GaMono
import audio.glinki.fmradio.ui.theme.LocalPalette

@Composable
fun LrMeters(
    rmsL: Float,
    rmsR: Float,
    peakL: Float,
    peakR: Float,
    modifier: Modifier = Modifier,
    barWidth: androidx.compose.ui.unit.Dp = 300.dp,
) {
    val pal = LocalPalette.current
    Column(modifier.width(barWidth)) {
        MeterRow("L", rmsL, peakL)
        Spacer(Modifier.height(6.dp))
        MeterRow("R", rmsR, peakR)
    }
}

@Composable
private fun MeterRow(label: String, rms: Float, peak: Float) {
    val pal = LocalPalette.current
    Box(Modifier.fillMaxWidth().height(8.dp)) {
        Text(
            label,
            color = pal.soft,
            fontFamily = GaMono,
            fontSize = 9.sp,
            letterSpacing = 0.6.sp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-18).dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(1.dp))
                .background(pal.rule),
        ) {
            val f = rms.coerceIn(0f, 1f)
            Box(
                Modifier
                    .fillMaxWidth(f)
                    .height(2.dp)
                    .background(pal.accent, RoundedCornerShape(1.dp)),
            )
        }
        val pk = peak.coerceIn(0f, 1f)
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(pk)
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .width(1.dp)
                    .height(4.dp)
                    .offset(y = 0.dp)
                    .background(pal.ink),
            )
        }
    }
}
