package audio.glinki.fmradio

import audio.glinki.fmradio.model.Genre
import audio.glinki.fmradio.model.VolumeMath
import audio.glinki.fmradio.model.formatIcy
import audio.glinki.fmradio.model.formatSleep
import audio.glinki.fmradio.radio.RadioBrowserClient
import audio.glinki.fmradio.ui.components.ChromeCopy
import audio.glinki.fmradio.ui.theme.GlinkiPalette
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeTest {
    @Test fun defaultIsMinusSix() {
        val lin = VolumeMath.defaultLinear()
        val db = VolumeMath.linearToDb(lin)
        assertEquals(-6.0f, db, 0.15f)
        assertEquals("−6.0 dB", VolumeMath.formatDb(db))
    }

    @Test fun defaultIsAudibleNotZero() {
        val lin = VolumeMath.defaultLinear()
        assertTrue("default linear volume must be clearly above silence, was $lin", lin > 0.2f)
        assertTrue("default linear volume must stay below unity, was $lin", lin < 1f)
        assertTrue(VolumeMath.dbToLinear(0f) > 0.99f)
    }

    @Test fun unityIsZero() {
        assertEquals(0.0f, VolumeMath.linearToDb(1f), 0.01f)
        assertEquals("0.0 dB", VolumeMath.formatDb(0f))
    }

    @Test fun silenceIsFloor() {
        assertEquals(VolumeMath.MIN_DB, VolumeMath.linearToDb(0f), 0.01f)
        assertTrue(VolumeMath.formatDb(VolumeMath.MIN_DB).contains("∞"))
    }

    @Test fun roundTrip() {
        for (db in listOf(-48f, -24f, -12f, -6f, -1f, 0f)) {
            val lin = VolumeMath.dbToLinear(db)
            assertEquals(db, VolumeMath.linearToDb(lin), 0.2f)
        }
    }

    @Test fun fractionEnds() {
        assertEquals(0f, VolumeMath.linearToFraction(0f), 0.001f)
        assertEquals(1f, VolumeMath.linearToFraction(1f), 0.001f)
    }
}

class FormatTest {
    @Test fun icyEllipsis() {
        assertEquals("…", formatIcy(null))
        assertEquals("…", formatIcy(""))
        assertEquals("…", formatIcy("   "))
        assertEquals("Boney James — It's All Good", formatIcy("Boney James — It's All Good"))
    }

    @Test fun sleepClock() {
        assertEquals("29:12", formatSleep(29 * 60_000L + 12_000L))
        assertEquals("0:00", formatSleep(0))
        assertEquals("0:00", formatSleep(-5))
        assertEquals("1:05", formatSleep(65_000L))
    }
}

class GenreTest {
    @Test fun fromId() {
        assertEquals(Genre.Jazz, Genre.fromId("jazz"))
        assertEquals(Genre.Jazz, Genre.fromId("unknown"))
        assertEquals(Genre.Fav, Genre.fromId("fav"))
        assertEquals("jazz", Genre.Jazz.tag)
        assertEquals("", Genre.All.tag)
        assertEquals("", Genre.Fav.tag)
    }

    @Test fun favIsFirstChip() {
        // Chip row iterates Genre.entries; FAV must sit before ALL.
        assertEquals(Genre.Fav, Genre.entries.first())
        assertEquals(Genre.All, Genre.entries[1])
        assertEquals(Genre.Jazz, Genre.entries[2])
        assertEquals("fav", Genre.Fav.id)
        // Persistence is by id, not ordinal — fav still round-trips.
        assertEquals(Genre.Fav, Genre.fromId("fav"))
        assertEquals(Genre.All, Genre.fromId("all"))
        assertEquals(Genre.Jazz, Genre.fromId("jazz"))
    }
}

class PaletteTest {
    @Test fun jazzDarkAccent() {
        val p = GlinkiPalette.make(true, Genre.Jazz)
        assertTrue(p.dark)
        // Neon Ink fuchsia / paper / cyan mark
        assertEquals(0xFFFF4EB8.toInt(), p.accent.toArgb())
        assertEquals(0xFF10151E.toInt(), p.paper.toArgb())
        assertEquals(0xFF5EF0EA.toInt(), p.chromeMark.toArgb())
    }

    @Test fun jazzLightAccent() {
        val p = GlinkiPalette.make(false, Genre.Jazz)
        assertEquals(0xFFC2186E.toInt(), p.accent.toArgb())
        assertEquals(0xFFF3F5F8.toInt(), p.paper.toArgb())
    }

    @Test fun genreShiftsAccent() {
        val jazz = GlinkiPalette.make(true, Genre.Jazz).accent
        val electronic = GlinkiPalette.make(true, Genre.Electronic).accent
        val fav = GlinkiPalette.make(true, Genre.Fav).accent
        assertTrue(jazz != electronic)
        assertTrue(jazz != fav)
    }

    @Test fun favChromeMatchesLauncher() {
        val p = GlinkiPalette.make(true, Genre.Fav)
        assertEquals(0xFF181028.toInt(), p.chrome0.toArgb())
        assertEquals(0xFF3A1450.toInt(), p.chrome1.toArgb())
        assertEquals(0xFF1C1434.toInt(), p.chrome2.toArgb())
        assertEquals(0xFF7AF4F0.toInt(), p.chromeMark.toArgb())
        assertEquals(0.52f, p.chromeMid, 0.001f)
    }

    @Test fun androidMakerIsUnescapedBrokenHeart() {
        assertEquals("SOMEONE STILL </3 U", ChromeCopy.MAKER)
        assertTrue(ChromeCopy.MAKER.contains("</3"))
        assertTrue(!ChromeCopy.MAKER.contains("&lt;"))
        assertEquals("RADIO BROWSER", ChromeCopy.FOOTER_LEFT)
        assertEquals("1.1", ChromeCopy.FOOTER_VERSION)
    }
}

class ParserTest {
    @Test fun stations() {
        val body = """
        [
          {"stationuuid":"abc","name":"  101 Smooth Jazz","country":"The United States","countrycode":"us",
           "tags":"jazz,easy listening","codec":"MP3","favicon":"","url_resolved":"https://ex.com/s.mp3",
           "url":"http://old","bitrate":192,"hls":0,"votes":44},
          {"stationuuid":"","name":"broken"},
          {"stationuuid":"xyz","name":"FIP","country":"France","countrycode":"FR","tags":"jazz",
           "codec":"AAC","url":"https://fip","bitrate":192,"hls":0,"votes":10}
        ]
        """.trimIndent()
        val list = RadioBrowserClient.parseStations(body)
        assertEquals(2, list.size)
        assertEquals("abc", list[0].uuid)
        assertEquals("101 Smooth Jazz", list[0].name)
        assertEquals("US", list[0].countryCode)
        assertEquals("https://ex.com/s.mp3", list[0].url)
        assertEquals(192, list[0].bitrate)
        assertEquals("https://fip", list[1].url)
    }

    @Test fun countries() {
        val body = """[{"name":"US","stationcount":7183},{"name":"FR","stationcount":2814},{"name":"X","stationcount":1}]"""
        val list = RadioBrowserClient.parseCountries(body, mapOf("US" to "United States", "FR" to "France"))
        assertEquals(2, list.size)
        assertEquals("United States", list[0].name)
        assertEquals(7183, list[0].count)
        assertEquals("France", list[1].name)
    }

    @Test fun resolvedUrl() {
        assertEquals("https://stream.example/live", RadioBrowserClient.parseResolvedUrl("""{"ok":"true","url":"https://stream.example/live"}"""))
        assertEquals(null, RadioBrowserClient.parseResolvedUrl("""{"ok":"false"}"""))
    }

    @Test fun serversNormalizeHttps() {
        val body = """[{"name":"http://de1.api.radio-browser.info"},{"name":"nl1.api.radio-browser.info"}]"""
        val s = RadioBrowserClient.parseServers(body)
        assertEquals("https://de1.api.radio-browser.info", s[0])
        assertEquals("https://nl1.api.radio-browser.info", s[1])
    }
}
