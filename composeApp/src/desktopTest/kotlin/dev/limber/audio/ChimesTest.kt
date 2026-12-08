package dev.limber.audio

import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioSystem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChimesTest {

    @Test
    fun everyCueIsAValidShortMonoWav() {
        for (cue in SoundCue.entries) {
            val stream = AudioSystem.getAudioInputStream(ByteArrayInputStream(Chimes.wav(cue)))
            assertEquals(1, stream.format.channels, cue.name)
            assertEquals(16, stream.format.sampleSizeInBits, cue.name)
            assertEquals(Chimes.SAMPLE_RATE.toFloat(), stream.format.sampleRate, cue.name)
            val seconds = stream.frameLength.toFloat() / stream.format.frameRate
            assertTrue(seconds in 0.2f..1.5f, "${cue.name} lasts $seconds s")
        }
    }

    @Test
    fun chimesStartAndEndQuietSoTheyNeverClick() {
        for (cue in SoundCue.entries) {
            val bytes = Chimes.wav(cue)
            fun sample(i: Int) = ((bytes[44 + 2 * i + 1].toInt() shl 8) or (bytes[44 + 2 * i].toInt() and 0xFF)).toShort().toInt()
            val count = (bytes.size - 44) / 2
            assertTrue(kotlin.math.abs(sample(0)) < 200, "${cue.name} starts loud")
            assertTrue(kotlin.math.abs(sample(count - 1)) < 3_000, "${cue.name} ends loud")
        }
    }

    @Test
    fun wavsAreRenderedOnce() {
        assertTrue(Chimes.wav(SoundCue.FINISH) === Chimes.wav(SoundCue.FINISH))
    }
}
