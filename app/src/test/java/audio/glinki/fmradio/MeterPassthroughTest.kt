package audio.glinki.fmradio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import audio.glinki.fmradio.playback.MeterAudioProcessor
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

@UnstableApi
class MeterPassthroughTest {

    @Test
    fun pcm16PassthroughCopiesAllSamplesAtUnityGain() {
        val processor = MeterAudioProcessor()
        val format = AudioProcessor.AudioFormat(
            /* sampleRate = */ 44100,
            /* channelCount = */ 2,
            /* encoding = */ C.ENCODING_PCM_16BIT,
        )
        processor.configure(format)
        processor.flush()

        val samples = shortArrayOf(1000, -2000, 3000, -4000, 12345, -32000, 1, -1)
        val input = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) input.putShort(s)
        input.flip()
        val expected = ByteArray(input.remaining())
        val savedPos = input.position()
        input.get(expected)
        input.position(savedPos)

        processor.queueInput(input)
        assertEquals("input must be fully consumed so ExoPlayer can advance", 0, input.remaining())

        val output = processor.getOutput()
        assertEquals("output must contain the same number of bytes as the input", expected.size, output.remaining())
        val got = ByteArray(output.remaining())
        output.order(ByteOrder.LITTLE_ENDIAN)
        output.get(got)
        assertArrayEquals(
            "processor is a meter tap: at unity it must return the same PCM it consumed",
            expected,
            got,
        )
        assertTrue("meters should see the energy of the test buffer", processor.peakL > 0f || processor.peakR > 0f)
    }

    @Test
    fun floatPassthroughCopiesAllSamples() {
        val processor = MeterAudioProcessor()
        val format = AudioProcessor.AudioFormat(
            /* sampleRate = */ 48000,
            /* channelCount = */ 2,
            /* encoding = */ C.ENCODING_PCM_FLOAT,
        )
        processor.configure(format)
        processor.flush()

        val samples = floatArrayOf(0.25f, -0.5f, 0.75f, -0.125f)
        val input = ByteBuffer.allocate(samples.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) input.putFloat(s)
        input.flip()
        val expected = ByteArray(input.remaining())
        val savedPos = input.position()
        input.get(expected)
        input.position(savedPos)

        processor.queueInput(input)
        assertEquals(0, input.remaining())
        val output = processor.getOutput()
        assertEquals(expected.size, output.remaining())
        val got = ByteArray(output.remaining())
        output.get(got)
        assertArrayEquals(expected, got)
    }
}
