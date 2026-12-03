package audio.glinki.fmradio.playback

import android.app.PendingIntent
import android.os.Build
import android.app.NotificationManager
import android.app.NotificationChannel
import android.app.Notification
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Metadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.metadata.icy.IcyInfo
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import audio.glinki.fmradio.MainActivity
import audio.glinki.fmradio.R
import audio.glinki.fmradio.model.Station
import audio.glinki.fmradio.model.VolumeMath
import audio.glinki.fmradio.radio.RADIO_USER_AGENT
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class RadioService : MediaSessionService() {

    inner class LocalBinder : Binder() {
        val service: RadioService get() = this@RadioService
    }

    private val binder = LocalBinder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val meter = MeterAudioProcessor()

    private lateinit var player: ExoPlayer
    private var mediaSession: MediaSession? = null
    private var sleepJob: Job? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        instance = this

        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(RADIO_USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)
            .setKeepPostFor302Redirects(true)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs */ 3_500,
                /* maxBufferMs */ 20_000,
                /* bufferForPlaybackMs */ 1_500,
                /* bufferForPlaybackAfterRebufferMs */ 3_000,
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: android.content.Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean,
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessors(arrayOf(meter))
                    .build()
            }
        }

        player = ExoPlayer.Builder(this, renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(this).setDataSourceFactory(httpFactory))
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.volume = VolumeMath.defaultLinear()
        player.addListener(listener)

        val sessionActivity = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        mediaSession = MediaSession.Builder(this, player)
            .setId("fm-radio")
            .setSessionActivity(sessionActivity)
            .build()

        ensurePlaybackChannel()

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(PLAYBACK_CHANNEL_ID)
            .setChannelName(R.string.notification_channel_name)
            .setNotificationId(0xF11)
            .build()
        notificationProvider.setSmallIcon(R.drawable.ic_notification)
        setMediaNotificationProvider(notificationProvider)
        // Register the session with MediaNotificationManager. Without this, Media3 never
        // posts the media notification or startForeground, because the UI talks to the
        // service only through a local Binder and never opens a MediaController.
        addSession(mediaSession!!)

        RadioSession.attach(this)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onBind(intent: Intent?): IBinder? {
        val media = super.onBind(intent)
        if (intent?.action == null || intent.action == ACTION_BIND_LOCAL) return binder
        return media ?: binder
    }

    override fun onDestroy() {
        RadioSession.detach(this)
        sleepJob?.cancel()
        instance = null
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        scope.cancel()
        super.onDestroy()
    }

    fun playStation(station: Station, url: String) {
        val playUrl = url.ifBlank { station.url }
        if (playUrl.isBlank()) {
            _state.update { it.copy(error = "No stream URL", station = station, playing = false) }
            return
        }
        meter.resetMeters()
        val meta = SessionMedia.metadata(
            stationName = station.name,
            artistOrIcy = station.country.ifBlank { station.countryCode },
            artworkPng = artworkBytes(),
        )
        val item = MediaItem.Builder()
            .setUri(playUrl)
            .setMediaId(station.uuid)
            .setMediaMetadata(meta)
            .build()
        _state.update {
            it.copy(
                station = station,
                resolvedUrl = playUrl,
                icy = "",
                error = null,
                buffering = true,
                playing = true,
            )
        }
        player.setMediaItem(item)
        player.prepare()
        player.playWhenReady = true
    }

    fun togglePlayStop() {
        if (player.isPlaying || player.playWhenReady) {
            player.pause()
            player.playWhenReady = false
        } else {
            if (player.mediaItemCount == 0) return
            player.playWhenReady = true
            player.play()
        }
    }

    fun stopPlayback() {
        player.playWhenReady = false
        player.stop()
        meter.resetMeters()
        _state.update { it.copy(playing = false, buffering = false, icy = "") }
    }

    fun setVolume(linear: Float) {
        val v = linear.coerceIn(0f, 1f)
        player.volume = v
        _state.update { it.copy(volume = v) }
    }

    fun setSleepMinutes(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepUntilElapsed = null) }
            return
        }
        val until = android.os.SystemClock.elapsedRealtime() + minutes * 60_000L
        _state.update { it.copy(sleepUntilElapsed = until) }
        sleepJob = scope.launch {
            delay(minutes * 60_000L)
            if (isActive) {
                stopPlayback()
                _state.update { it.copy(sleepUntilElapsed = null) }
            }
        }
    }

    fun clearSleep() = setSleepMinutes(0)

    private fun artworkBytes(): ByteArray {
        val bmp = Artwork.radioMark(256)
        val out = java.io.ByteArrayOutputStream()
        bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        bmp.recycle()
        return out.toByteArray()
    }

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            publish()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            publish()
            if (playbackState == Player.STATE_IDLE && _state.value.error != null) {
                // keep error
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    playing = false,
                    buffering = false,
                    error = error.message ?: "Playback error",
                )
            }
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            val t = listOf(mediaMetadata.title, mediaMetadata.artist, mediaMetadata.subtitle)
                .mapNotNull { it?.toString()?.trim() }
                .firstOrNull { it.isNotEmpty() && it != _state.value.station?.name }
            if (!t.isNullOrBlank()) {
                // only use as ICY if it looks like a track, not the station
                _state.update { st ->
                    if (st.icy.isEmpty()) st.copy(icy = t) else st
                }
            }
        }

        override fun onMetadata(metadata: Metadata) {
            val title = extractIcy(metadata) ?: return
            _state.update { it.copy(icy = title) }
            // Refresh session metadata so the lock-screen / shade player shows the track.
            val item = player.currentMediaItem ?: return
            player.replaceMediaItem(
                player.currentMediaItemIndex.coerceAtLeast(0),
                item.buildUpon()
                    .setMediaMetadata(
                        SessionMedia.metadata(
                            stationName = _state.value.station?.name ?: item.mediaMetadata.title?.toString().orEmpty(),
                            artistOrIcy = title,
                            artworkPng = item.mediaMetadata.artworkData,
                        ),
                    )
                    .build(),
            )
        }
    }

    private fun extractIcy(metadata: Metadata): String? {
        for (i in 0 until metadata.length()) {
            when (val entry = metadata[i]) {
                is IcyInfo -> {
                    val t = entry.title?.trim().orEmpty()
                    if (t.isNotEmpty()) return t
                }
                else -> {
                    val raw = entry.toString()
                    // TextInformationFrame / Id3 typically includes "title=" or TIT2
                    val t = entry.javaClass.simpleName
                    runCatching {
                        val m = entry.javaClass.methods.firstOrNull { it.name == "getValue" && it.parameterCount == 0 }
                            ?: entry.javaClass.methods.firstOrNull { it.name == "value" }
                        val v = (m?.invoke(entry) as? String)?.trim().orEmpty()
                        if (v.isNotEmpty() && v.length < 200) return v
                    }
                    if (t.contains("Id3", true) || raw.contains("TIT2") || raw.contains("StreamTitle")) {
                        val extracted = Regex("StreamTitle='([^']*)'")
                            .find(raw)?.groupValues?.getOrNull(1)?.trim()
                        if (!extracted.isNullOrEmpty()) return extracted
                    }
                }
            }
        }
        return null
    }

    private fun publish() {
        val buffering = player.playbackState == Player.STATE_BUFFERING
        val ready = player.playbackState == Player.STATE_READY
        _state.update {
            it.copy(
                playing = player.playWhenReady && player.playbackState != Player.STATE_IDLE &&
                    player.playbackState != Player.STATE_ENDED,
                buffering = buffering,
                ready = ready,
                volume = player.volume,
            )
        }
    }

    private fun ensurePlaybackChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(PLAYBACK_CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            PLAYBACK_CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        channel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        channel.setShowBadge(false)
        channel.setSound(null, null)
        channel.enableVibration(false)
        channel.description = getString(R.string.notification_channel_desc)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_BIND_LOCAL = "audio.glinki.fmradio.BIND_LOCAL"
        const val PLAYBACK_CHANNEL_ID = "radio_huba_playback"

        @Volatile
        var instance: RadioService? = null
            private set
    }
}

object RadioSession {
    @Volatile
    private var service: RadioService? = null

    val attached = MutableStateFlow(false)

    fun attach(s: RadioService) {
        service = s
        attached.value = true
    }

    fun detach(s: RadioService) {
        if (service == s) {
            service = null
            attached.value = false
        }
    }

    fun get(): RadioService? = service
}
