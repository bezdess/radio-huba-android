package audio.glinki.fmradio.playback

import audio.glinki.fmradio.model.Station

data class PlaybackState(
    val station: Station? = null,
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val ready: Boolean = false,
    val icy: String = "",
    val volume: Float = audio.glinki.fmradio.model.VolumeMath.defaultLinear(),
    val error: String? = null,
    val sleepUntilElapsed: Long? = null,
    val resolvedUrl: String? = null,
)
