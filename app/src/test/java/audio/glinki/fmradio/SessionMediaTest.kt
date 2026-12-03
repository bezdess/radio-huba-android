package audio.glinki.fmradio

import audio.glinki.fmradio.playback.SessionMedia
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SessionMediaTest {
    @Test
    fun titleIsStationAndArtistIsIcyTrack() {
        val meta = SessionMedia.metadata(
            stationName = "101 Smooth Jazz",
            artistOrIcy = "Boney James — It's All Good",
        )
        assertEquals("101 Smooth Jazz", meta.title?.toString())
        assertEquals("Boney James — It's All Good", meta.artist?.toString())
        assertEquals(true, meta.isPlayable)
        assertEquals(false, meta.isBrowsable)
    }

    @Test
    fun blankIcyLeavesArtistEmpty() {
        val meta = SessionMedia.metadata(stationName = "FIP", artistOrIcy = "  ")
        assertEquals("FIP", meta.title?.toString())
        assertTrue(meta.artist.isNullOrBlank())
    }

    @Test
    fun artworkBytesArePreserved() {
        val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A)
        val meta = SessionMedia.metadata("Jazz", "Track", png)
        assertArrayEquals(png, meta.artworkData)
    }

    @Test
    fun nullArtworkIsOmitted() {
        val meta = SessionMedia.metadata("Jazz")
        assertNull(meta.artworkData)
    }
}

class ManifestContractTest {
    @Test
    fun mediaSessionServiceIsExportedAsForegroundMediaPlayback() {
        val candidates = listOf(
            File("src/main/AndroidManifest.xml"),
            File("app/src/main/AndroidManifest.xml"),
        )
        val manifest = candidates.firstOrNull { it.isFile }?.readText()
            ?: throw AssertionError("AndroidManifest.xml not found from ${File(".").absolutePath}")
        assertTrue("POST_NOTIFICATIONS", manifest.contains("android.permission.POST_NOTIFICATIONS"))
        assertTrue("FOREGROUND_SERVICE", manifest.contains("android.permission.FOREGROUND_SERVICE"))
        assertTrue(
            "FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            manifest.contains("android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"),
        )
        assertTrue(
            "MediaSessionService intent-filter",
            manifest.contains("androidx.media3.session.MediaSessionService"),
        )
        assertTrue("foregroundServiceType", manifest.contains("foregroundServiceType=\"mediaPlayback\""))
        assertTrue("service exported", Regex("playback\\.RadioService\"[\\s\\S]*?android:exported=\"true\"").containsMatchIn(manifest))
    }
}
