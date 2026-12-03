package audio.glinki.fmradio.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import audio.glinki.fmradio.model.Genre
import kotlin.math.cos
import kotlin.math.sin

data class GlinkiPalette(
    val dark: Boolean,
    val page: Color,
    val paper: Color,
    val ink: Color,
    val soft: Color,
    val rule: Color,
    val accent: Color,
    val chromeMark: Color,
    val selBg: Color,
    val chrome0: Color,
    val chrome1: Color,
    val chrome2: Color,
    val chromeMid: Float,
    val status: Color = Color(0xFFF4F7FB),
    val footerInk: Color = Color(0xFFC5D0DC),
    val title: Color = Color(0xFFF4F7FB),
    val maker: Color = Color(0xFFC5D0DC),
    val pill: Color = Color(0x52F4F7FB),
) {
    fun chromeBrush(reverse: Boolean = false): Brush =
        chromeGradient(chrome0, chrome1, chrome2, chromeMid, reverse)

    companion object {
        fun make(darkTheme: Boolean, genre: Genre): GlinkiPalette {
            val page: Color
            val paper: Color
            val ink: Color
            val soft: Color
            val rule: Color
            if (darkTheme) {
                page = Color(0xFF090D14)
                paper = Color(0xFF10151E)
                ink = Color(0xFFE8EEF4)
                soft = Color(0xFF8B97A6)
                rule = Color(0xFF263040)
            } else {
                page = Color(0xFFE4E8EE)
                paper = Color(0xFFF3F5F8)
                ink = Color(0xFF1C2430)
                soft = Color(0xFF6A7380)
                rule = Color(0xFFD5DAE2)
            }
            val (c0, c1, c2, mid, mark, accent) = chromeFor(darkTheme, genre)
            val sel = accent.copy(alpha = if (darkTheme) 0.08f else 0.08f)
            return GlinkiPalette(
                dark = darkTheme, page = page, paper = paper, ink = ink, soft = soft,
                rule = rule, accent = accent, chromeMark = mark, selBg = sel,
                chrome0 = c0, chrome1 = c1, chrome2 = c2, chromeMid = mid,
            )
        }

        private fun chromeFor(dark: Boolean, genre: Genre): Ch = when (genre) {
            // Neon Ink: navy/violet chrome, fuchsia accents, cyan marks — hue shifts per genre.
            Genre.Jazz, Genre.All -> Ch(
                0xFF101828, 0xFF1A1540, 0xFF121A32, 0.52f,
                0xFF5EF0EA, if (dark) 0xFFFF4EB8 else 0xFFC2186E,
            )
            Genre.Electronic -> Ch(
                0xFF0C1E2C, 0xFF123044, 0xFF0E2434, 0.52f,
                0xFFFF4EB8, if (dark) 0xFF3EEFFF else 0xFF0A7A86,
            )
            Genre.Ambient -> Ch(
                0xFF101828, 0xFF152838, 0xFF121E30, 0.52f,
                0xFFE89AD0, if (dark) 0xFF7EC8F0 else 0xFF1A6A88,
            )
            Genre.Rock -> Ch(
                0xFF1A1028, 0xFF301038, 0xFF1C122C, 0.52f,
                0xFF7EF0EA, if (dark) 0xFFFF3A9A else 0xFFB01462,
            )
            Genre.Pop -> Ch(
                0xFF181028, 0xFF3A1450, 0xFF1C1434, 0.52f,
                0xFF7AF4F0, if (dark) 0xFFFF62C8 else 0xFFC02080,
            )
            Genre.Classical -> Ch(
                0xFF121A2C, 0xFF1A2840, 0xFF152030, 0.52f,
                0xFFE89AD0, if (dark) 0xFF7EC8F0 else 0xFF1A6A88,
            )
            Genre.Hiphop -> Ch(
                0xFF1A1024, 0xFF38143C, 0xFF1C1230, 0.52f,
                0xFF5EF0EA, if (dark) 0xFFFF5AB0 else 0xFFB01470,
            )
            Genre.Metal -> Ch(
                0xFF140C1C, 0xFF280C28, 0xFF160E20, 0.52f,
                0xFF7EF0EA, if (dark) 0xFFFF2E86 else 0xFF9A1058,
            )
            Genre.Folk -> Ch(
                0xFF161428, 0xFF2A2040, 0xFF1A1830, 0.52f,
                0xFFB3D9E0, if (dark) 0xFFF06AA8 else 0xFFA83070,
            )
            Genre.World -> Ch(
                0xFF0E1C2C, 0xFF164050, 0xFF122830, 0.52f,
                0xFFFF4EB8, if (dark) 0xFF4AD4E0 else 0xFF0A7A86,
            )
            Genre.Reggae -> Ch(
                0xFF0E2420, 0xFF163830, 0xFF102828, 0.52f,
                0xFFFF62C8, if (dark) 0xFF3EE0C8 else 0xFF0A7A72,
            )
            Genre.Latin -> Ch(
                0xFF1C1028, 0xFF3A1040, 0xFF221430, 0.52f,
                0xFF5EF0EA, if (dark) 0xFFFF5A9E else 0xFFB01462,
            )
            Genre.Blues -> Ch(
                0xFF121428, 0xFF1C2040, 0xFF141830, 0.52f,
                0xFFC989B4, if (dark) 0xFF88A8E0 else 0xFF2A4A88,
            )
            Genre.Soul -> Ch(
                0xFF1A1024, 0xFF341034, 0xFF1C1230, 0.52f,
                0xFF7AE0E6, if (dark) 0xFFFF6AB0 else 0xFFB01868,
            )
            Genre.Country -> Ch(
                0xFF181424, 0xFF2C2038, 0xFF1C1830, 0.52f,
                0xFFB3D9E0, if (dark) 0xFFE070A8 else 0xFFA03870,
            )
            Genre.News -> Ch(
                0xFF101828, 0xFF1A2838, 0xFF142030, 0.52f,
                0xFF5EF0EA, if (dark) 0xFF7EC8F0 else 0xFF1A6A88,
            )
            Genre.Talk -> Ch(
                0xFF141624, 0xFF222838, 0xFF181C2C, 0.52f,
                0xFFE89AD0, if (dark) 0xFFC989B4 else 0xFF8A4070,
            )
            Genre.Fav -> Ch(
                0xFF181028, 0xFF3A1450, 0xFF1C1434, 0.52f,
                0xFF7AF4F0, if (dark) 0xFFFF62C8 else 0xFFC02080,
            )
        }
    }
}

private data class Ch(
    val c0: Color, val c1: Color, val c2: Color,
    val mid: Float, val mark: Color, val accent: Color,
)

private fun Ch(c0: Long, c1: Long, c2: Long, mid: Float, mark: Long, accent: Long) =
    Ch(Color(c0), Color(c1), Color(c2), mid, Color(mark), Color(accent))

fun chromeGradient(
    c0: Color, c1: Color, c2: Color, mid: Float, reverse: Boolean,
): Brush {
    val start = if (reverse) c2 else c0
    val end = if (reverse) c0 else c2
    val midColor = c1
    val midStop = if (reverse) 1f - mid else mid
    return Brush.linearGradient(
        colorStops = arrayOf(0f to start, midStop to midColor, 1f to end),
        start = gradientStart(),
        end = gradientEnd(),
    )
}

private fun gradientStart(): Offset {
    val theta = Math.toRadians(115.0)
    val dx = sin(theta).toFloat()
    val dy = -cos(theta).toFloat()
    return Offset(-dx * 600f, -dy * 600f)
}

private fun gradientEnd(): Offset {
    val theta = Math.toRadians(115.0)
    val dx = sin(theta).toFloat()
    val dy = -cos(theta).toFloat()
    return Offset(dx * 600f, dy * 600f)
}
