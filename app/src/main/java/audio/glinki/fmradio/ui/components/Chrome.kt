package audio.glinki.fmradio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import audio.glinki.fmradio.ui.theme.GaMono
import audio.glinki.fmradio.ui.theme.GaSans
import audio.glinki.fmradio.ui.theme.LocalPalette

/** Android-only chrome copy. Kept in Kotlin so '</3' is never XML-escaped. */
object ChromeCopy {
    const val MAKER = "SOMEONE STILL </3 U"
    const val FOOTER_LEFT = "RADIO BROWSER"
    const val FOOTER_VERSION = "1.1"
}

private val NoLigatures = TextStyle(fontFeatureSettings = "liga 0, calt 0")

@Composable
fun AppHeader(
    darkTheme: Boolean,
    sleepActive: Boolean,
    onSleep: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val pal = LocalPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(pal.chromeBrush(reverse = false))
            .padding(WindowInsets.statusBars.asPaddingValues()),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioMarkIcon(pal.chromeMark, Modifier.size(40.dp), size = 40.dp, accent = pal.accent)
            Column(Modifier.padding(start = 11.dp).weight(1f)) {
                Text(
                    "Radio Huba",
                    color = pal.title,
                    fontFamily = GaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 26.sp,
                    letterSpacing = (-1.1).sp,
                    lineHeight = 28.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    ChromeCopy.MAKER,
                    color = pal.maker,
                    fontFamily = GaMono,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                    style = NoLigatures,
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
            HeaderIcon(onClick = onSleep, active = sleepActive) {
                TimerIcon(if (sleepActive) pal.chromeMark else pal.title, Modifier.size(16.dp))
            }
            HeaderIcon(onClick = onToggleTheme, active = false) {
                if (darkTheme) SunIcon(pal.title, Modifier.size(16.dp))
                else MoonIcon(pal.title, Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun HeaderIcon(onClick: () -> Unit, active: Boolean, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun AppFooter(
    mid: String,
    midAccent: Boolean = false,
) {
    val pal = LocalPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(pal.chromeBrush(reverse = true)),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .widthIn(min = 0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(pal.chromeMark),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    ChromeCopy.FOOTER_LEFT,
                    color = pal.chromeMark,
                    fontFamily = GaMono,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                    style = NoLigatures,
                )
            }
            Text(
                mid,
                color = if (midAccent) pal.chromeMark else pal.footerInk,
                fontFamily = GaMono,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                style = NoLigatures,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            Text(
                ChromeCopy.FOOTER_VERSION,
                color = pal.footerInk,
                fontFamily = GaMono,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                textAlign = TextAlign.End,
                style = NoLigatures,
                modifier = Modifier.weight(1f).widthIn(min = 0.dp),
            )
        }
        Spacer(Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
    }
}

@Composable
fun clickableNoRipple(onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    return Modifier.clickable(interactionSource = src, indication = null, onClick = onClick)
}

@Suppress("UnusedReceiverParameter")
fun RowScope.unused() {}
