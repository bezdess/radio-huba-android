package audio.glinki.fmradio.playback

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.sqrt

@UnstableApi
class MeterAudioProcessor : BaseAudioProcessor() {

    companion object {
        const val WAVE_POINTS = 96
    }

    private var channelCount = 2
    private var sampleRate = 44100
    private var encoded = C.ENCODING_PCM_16BIT

    private val peakLBits = AtomicInteger(0)
    private val peakRBits = AtomicInteger(0)
    private val rmsLBits = AtomicInteger(0)
    private val rmsRBits = AtomicInteger(0)
    private val waveLock = Any()
    private val waveL = FloatArray(WAVE_POINTS)
    private val waveR = FloatArray(WAVE_POINTS)
    private var waveIndex = 0
    private val lastUpdateNs = AtomicLong(0)

    // Envelope state (audio thread only)
    private var envPeakL = 0f
    private var envPeakR = 0f
    private var accL = 0.0
    private var accR = 0.0
    private var accN = 0
    private var waveAccL = 0.0
    private var waveAccR = 0.0
    private var waveN = 0
    private var waveBucket = 0

    val peakL: Float get() = Float.fromBits(peakLBits.get())
    val peakR: Float get() = Float.fromBits(peakRBits.get())
    val rmsL: Float get() = Float.fromBits(rmsLBits.get())
    val rmsR: Float get() = Float.fromBits(rmsRBits.get())

    fun copyWave(destL: FloatArray, destR: FloatArray) {
        synchronized(waveLock) {
            val n = minOf(destL.size, destR.size, WAVE_POINTS)
            val start = waveIndex
            for (i in 0 until n) {
                val src = (start + i) % WAVE_POINTS
                destL[i] = waveL[src]
                destR[i] = waveR[src]
            }
        }
    }

    fun resetMeters() {
        peakLBits.set(0); peakRBits.set(0); rmsLBits.set(0); rmsRBits.set(0)
        synchronized(waveLock) {
            waveL.fill(0f); waveR.fill(0f); waveIndex = 0
        }
        envPeakL = 0f; envPeakR = 0f
        accL = 0.0; accR = 0.0; accN = 0
        waveAccL = 0.0; waveAccR = 0.0; waveN = 0
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        val enc = inputAudioFormat.encoding
        val ok = enc == C.ENCODING_PCM_16BIT || enc == C.ENCODING_PCM_FLOAT
        if (!ok) throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        channelCount = inputAudioFormat.channelCount.coerceAtLeast(1)
        sampleRate = inputAudioFormat.sampleRate
        encoded = enc
        // ~ wave point every 8ms so 96 points ≈ 0.77 s
        waveBucket = (sampleRate * 0.008f).toInt().coerceAtLeast(64)
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return
        // Analyze a view so we never consume the input before the passthrough copy.
        // (If position is advanced here, replaceOutputBuffer + put would write 0 bytes
        // and the sink would stay silent while meters still moved.)
        analyze(inputBuffer.asReadOnlyBuffer())
        val out = replaceOutputBuffer(remaining)
        out.put(inputBuffer)
        out.flip()
    }

    private fun analyze(buf: ByteBuffer) {
        val ch = channelCount
        val isFloat = encoded == C.ENCODING_PCM_FLOAT
        val pos = buf.position()
        val end = buf.limit()
        var i = pos
        var localPeakL = 0f
        var localPeakR = 0f
        while (i < end) {
            val l: Float
            val r: Float
            if (isFloat) {
                l = buf.getFloat(i)
                if (ch > 1) {
                    r = buf.getFloat(i + 4)
                    i += 4 * ch
                } else {
                    r = l
                    i += 4
                }
            } else {
                val sl = buf.getShort(i)
                l = sl / 32768f
                if (ch > 1) {
                    val sr = buf.getShort(i + 2)
                    r = sr / 32768f
                    i += 2 * ch
                } else {
                    r = l
                    i += 2
                }
            }
            val al = kotlin.math.abs(l)
            val ar = kotlin.math.abs(r)
            if (al > localPeakL) localPeakL = al
            if (ar > localPeakR) localPeakR = ar
            accL += (l * l).toDouble()
            accR += (r * r).toDouble()
            accN++
            waveAccL += l.toDouble()
            waveAccR += r.toDouble()
            waveN++
            if (waveN >= waveBucket) {
                val n = waveN.coerceAtLeast(1)
                pushWave((waveAccL / n).toFloat(), (waveAccR / n).toFloat())
                waveAccL = 0.0; waveAccR = 0.0; waveN = 0
            }
        }
        // Do not advance buf.position: callers may still need to copy the same range.

        // Peak envelope: fast attack, medium release (~120 ms)
        val release = 0.86f
        envPeakL = if (localPeakL >= envPeakL) localPeakL else envPeakL * release
        envPeakR = if (localPeakR >= envPeakR) localPeakR else envPeakR * release
        peakLBits.set(envPeakL.toBits())
        peakRBits.set(envPeakR.toBits())

        // Publish RMS about every 16 ms
        val now = System.nanoTime()
        val last = lastUpdateNs.get()
        if (accN > 0 && now - last > 16_000_000L) {
            val n = accN
            val rl = sqrt((accL / n).toFloat())
            val rr = sqrt((accR / n).toFloat())
            rmsLBits.set(rl.toBits())
            rmsRBits.set(rr.toBits())
            accL = 0.0; accR = 0.0; accN = 0
            lastUpdateNs.set(now)
        }
    }

    private fun pushWave(l: Float, r: Float) {
        synchronized(waveLock) {
            waveL[waveIndex] = l.coerceIn(-1f, 1f)
            waveR[waveIndex] = r.coerceIn(-1f, 1f)
            waveIndex = (waveIndex + 1) % WAVE_POINTS
        }
    }

    override fun onFlush() {
        // keep last meters; only clear on reset
    }

    override fun onReset() {
        resetMeters()
    }
}

