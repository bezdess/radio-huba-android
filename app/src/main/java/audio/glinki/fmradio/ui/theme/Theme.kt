package audio.glinki.fmradio.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import audio.glinki.fmradio.model.Genre

val LocalPalette = staticCompositionLocalOf { GlinkiPalette.make(true, Genre.Jazz) }

@Composable
fun FmRadioTheme(
    darkTheme: Boolean,
    genre: Genre,
    content: @Composable () -> Unit,
) {
    val palette = GlinkiPalette.make(darkTheme, genre)
    CompositionLocalProvider(LocalPalette provides palette) {
        content()
    }
}
