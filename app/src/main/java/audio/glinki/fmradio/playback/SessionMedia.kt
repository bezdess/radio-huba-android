package audio.glinki.fmradio.playback

import androidx.media3.common.MediaMetadata

/**
 * Media metadata shown on the lock-screen / shade player and in the MediaSession.
 * Title is the station name; artist is the ICY track (or a country fallback).
 */
object SessionMedia {
    fun metadata(
        stationName: String,
        artistOrIcy: String? = null,
        artworkPng: ByteArray? = null,
    ): MediaMetadata {
        val artist = artistOrIcy?.trim().orEmpty()
        val builder = MediaMetadata.Builder()
            .setTitle(stationName)
            .setIsBrowsable(false)
            .setIsPlayable(true)
        if (artist.isNotEmpty()) builder.setArtist(artist)
        if (artworkPng != null && artworkPng.isNotEmpty()) {
            builder.setArtworkData(artworkPng, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
        }
        return builder.build()
    }
}
