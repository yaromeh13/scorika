package ir.hamrahang.app.audio

import android.util.Log
import dev.kotlinds.fluidsynth.FluidSynthPlayer
import dev.kotlinds.fluidsynthkmp.FluidSynthPlayer
import ir.hamrahang.core.audio.AudioEngine

/**
 * Android AudioEngine backed by fluidsynth-kmp (real SF2 playback).
 */
class FluidSynthAudioEngine : AudioEngine {

    private val player = FluidSynthPlayer()
    private var loadedPath: String? = null

    init {
        runCatching {
            player.setGain(0.6f)
        }.onFailure {
            Log.w(TAG, "setGain failed: ${it.message}")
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

    override fun setProgram(channel: Int, program: Int) {
        runCatching {
            player.programChange(channel = channel.coerceIn(0, 15), program = program.coerceIn(0, 127))
        }.onFailure {
            Log.w(TAG, "setProgram failed: ${it.message}")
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
            Log.w(TAG, "noteOn failed: ${it.message}")
        }
    }

    override fun noteOff(channel: Int, midiNote: Int) {
        runCatching {
            player.noteOff(
                channel = channel.coerceIn(0, 15),
                key = midiNote.coerceIn(0, 127),
            )
        }.onFailure {
            Log.w(TAG, "noteOff failed: ${it.message}")
        }
    }

    override fun allNotesOff() {
        runCatching {
            for (ch in 0..15) {
                // CC 123 All Notes Off
                player.controlChange(channel = ch, controller = 123, value = 0)
            }
        }.onFailure {
            // Fallback: silence by releasing common range
            for (ch in 0..15) {
                for (n in 0..127) {
                    runCatching { player.noteOff(ch, n) }
                }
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
