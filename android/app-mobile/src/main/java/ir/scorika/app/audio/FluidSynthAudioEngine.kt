package ir.scorika.app.audio

import android.util.Log
import dev.kotlinds.fluidsynthkmp.AudioConfig
import dev.kotlinds.fluidsynthkmp.FluidSynthPlayer
import dev.kotlinds.fluidsynthkmp.Interpolation
import ir.scorika.core.audio.AudioEngine

/**
 * Android AudioEngine backed by fluidsynth-kmp (real SF2 playback).
 *
 * Package is [dev.kotlinds.fluidsynthkmp], not fluidsynth.
 */
class FluidSynthAudioEngine(
    val sampleRate: Int = 44100,
    val interpolation: Interpolation = Interpolation.NORMAL,
) : AudioEngine {

    private val player = FluidSynthPlayer(
        config = AudioConfig(
            sampleRate = sampleRate,
            interpolation = interpolation,
            periodSize = 64,
            periods = 2,
        )
    )
    private var loadedPath: String? = null

    @Volatile
    private var reverbEnabled = false

    @Volatile
    private var chorusEnabled = false

    init {
        runCatching {
            // Use unity gain: do not attenuate the SoundFont output here.
            player.setGain(1.0f)
            // Explicitly disable FluidSynth's built-in effects.
            player.setReverb(
                roomSize = 0.2,
                damping = 0.0,
                width = 100.0,
                level = 0.0,
            )
            player.setChorus(
                voiceCount = 3,
                level = 0.0,
                speed = 0.3,
                depth = 8.0,
            )
        }.onFailure {
            Log.w(TAG, "Failed to apply neutral synth settings: ${it.message}", it)
        }
    }

    override fun loadSoundFont(path: String): Boolean {
        return try {
            val id = player.loadSoundFont(path)
            val ok = id >= 0
            if (ok) {
                loadedPath = path
                // Default to program 0 on channel 0 (piano / first preset)
                player.programChange(channel = 0, program = 0)
                Log.i(TAG, "Loaded SoundFont id=$id path=$path")
            } else {
                Log.e(TAG, "loadSoundFont returned $id for $path")
            }
            ok
        } catch (t: Throwable) {
            Log.e(TAG, "loadSoundFont failed: ${t.message}", t)
            false
        }
    }

    override fun isReverbEnabled(): Boolean = reverbEnabled

    override fun setReverbEnabled(enabled: Boolean) {
        runCatching {
            player.setReverb(
                roomSize = 0.2,
                damping = 0.0,
                width = 100.0,
                level = if (enabled) 0.9 else 0.0,
            )
            reverbEnabled = enabled
        }.onFailure {
            Log.w(TAG, "setReverbEnabled failed: ${it.message}", it)
        }
    }

    override fun isChorusEnabled(): Boolean = chorusEnabled

    override fun setChorusEnabled(enabled: Boolean) {
        runCatching {
            player.setChorus(
                voiceCount = 3,
                level = if (enabled) 0.9 else 0.0,
                speed = 0.3,
                depth = 8.0,
            )
            chorusEnabled = enabled
        }.onFailure {
            Log.w(TAG, "setChorusEnabled failed: ${it.message}", it)
        }
    }

    override fun setProgram(channel: Int, program: Int) {
        runCatching {
            player.programChange(
                channel = channel.coerceIn(0, 15),
                program = program.coerceIn(0, 127),
            )
        }.onFailure {
            Log.w(TAG, "setProgram failed: ${it.message}", it)
        }
    }

    override fun noteOn(channel: Int, midiNote: Int, velocity: Float) {
        val vel = (velocity.coerceIn(0f, 1f) * 127f).toInt().coerceIn(1, 127)
        runCatching {
            player.noteOn(
                channel = channel.coerceIn(0, 15),
                key = midiNote.coerceIn(0, 127),
                velocity = vel,
            )
        }.onFailure {
            Log.w(TAG, "noteOn failed: ${it.message}", it)
        }
    }

    override fun noteOff(channel: Int, midiNote: Int) {
        runCatching {
            player.noteOff(
                channel = channel.coerceIn(0, 15),
                key = midiNote.coerceIn(0, 127),
            )
        }.onFailure {
            Log.w(TAG, "noteOff failed: ${it.message}", it)
        }
    }

    override fun allNotesOff() {
        // fluidsynth-kmp has no controlChange API; release active range on all channels.
        for (ch in 0..15) {
            for (n in 21..108) {
                runCatching { player.noteOff(ch, n) }
            }
        }
    }

    override fun release() {
        runCatching { allNotesOff() }
        runCatching { player.close() }
        loadedPath = null
    }

    companion object {
        private const val TAG = "FluidSynthEngine"
    }
}
