package dev.limber.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/** The moments in a routine that get a sound, so it can be followed without watching the screen. */
enum class SoundCue { STRETCH_START, SWITCH_SIDE, FINISH }

/**
 * Short bell-like chimes, synthesized as 16-bit mono WAV so no audio files ship with the app
 * (spec §4: none of YogaBase's clips may) and every platform player can open them.
 */
object Chimes {

    const val SAMPLE_RATE = 22_050

    private class Note(val hz: Double, val ms: Int)

    private val rendered: Map<SoundCue, ByteArray> by lazy {
        SoundCue.entries.associateWith { render(notesFor(it)) }
    }

    fun wav(cue: SoundCue): ByteArray = rendered.getValue(cue)

    private fun notesFor(cue: SoundCue): List<Note> = when (cue) {
        // A rising fourth: "here we go".
        SoundCue.STRETCH_START -> listOf(Note(E5, 110), Note(A5, 240))
        // Two even taps: "now the other side".
        SoundCue.SWITCH_SIDE -> listOf(Note(G5, 120), Note(G5, 220))
        // A major arpeggio that rings out: "done".
        SoundCue.FINISH -> listOf(Note(C5, 120), Note(E5, 120), Note(G5, 120), Note(C6, 480))
    }

    private fun render(notes: List<Note>): ByteArray {
        val samples = notes.flatMap { note -> tone(note).asIterable() }
        return wavFile(samples)
    }

    /** A sine with a soft octave overtone, a quick fade-in (no click) and a bell-like decay. */
    private fun tone(note: Note): ShortArray {
        val count = SAMPLE_RATE * note.ms / 1000
        val attack = SAMPLE_RATE * ATTACK_MS / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val rise = if (i < attack) i.toDouble() / attack else 1.0
            val decay = exp(-DECAY * i / count)
            val wave = sin(2 * PI * note.hz * t) + OVERTONE * sin(2 * PI * 2 * note.hz * t)
            (wave / (1 + OVERTONE) * rise * decay * VOLUME * Short.MAX_VALUE).roundToInt().toShort()
        }
    }

    private fun wavFile(samples: List<Short>): ByteArray {
        val dataBytes = samples.size * 2
        val out = ByteArray(HEADER_BYTES + dataBytes)
        var at = 0
        fun ascii(text: String) = text.forEach { out[at++] = it.code.toByte() }
        fun int32(v: Int) = repeat(4) { out[at++] = (v shr (8 * it)).toByte() }
        fun int16(v: Int) = repeat(2) { out[at++] = (v shr (8 * it)).toByte() }
        ascii("RIFF")
        int32(HEADER_BYTES - 8 + dataBytes)
        ascii("WAVE")
        ascii("fmt ")
        int32(16) // fmt chunk size
        int16(1) // PCM
        int16(1) // mono
        int32(SAMPLE_RATE)
        int32(SAMPLE_RATE * 2) // byte rate
        int16(2) // block align
        int16(16) // bits per sample
        ascii("data")
        int32(dataBytes)
        samples.forEach { int16(it.toInt()) }
        return out
    }

    private const val HEADER_BYTES = 44
    private const val ATTACK_MS = 6
    private const val DECAY = 3.0
    private const val OVERTONE = 0.25
    private const val VOLUME = 0.32

    private const val C5 = 523.25
    private const val E5 = 659.25
    private const val G5 = 783.99
    private const val A5 = 880.0
    private const val C6 = 1046.5
}
