package ir.scorika.core.audio

/**
 * Platform-agnostic synthesizer API for instruments and score playback.
 *
 * Android implementation will typically wrap FluidSynth + Oboe.
 * Other targets (desktop, etc.) can provide their own engine behind the same interface.
 *
 * Channels are MIDI channels 0..15. Multiple layers / parts map to different channels
 * with independent programs (instruments inside a SoundFont).
 */
interface AudioEngine {

    /** Load a SoundFont (.sf2). May be called more than once; last successful load wins. */
    fun loadSoundFont(path: String): Boolean

    /** Select GM/program instrument on [channel] (0..15). */
    fun setProgram(channel: Int, program: Int)

    /** Set MIDI channel volume (CC 7), with [volume] in 0..127. */
    fun setChannelVolume(channel: Int, volume: Int) {}

    /** Start a note. [midiNote] is 0..127, [velocity] is 0f..1f. */
    fun noteOn(channel: Int, midiNote: Int, velocity: Float = 1f)

    /** Stop a note on [channel]. */
    fun noteOff(channel: Int, midiNote: Int)

    /** Enable or disable the MIDI sustain pedal (CC 64) on [channel]. */
    fun setSustainEnabled(channel: Int, enabled: Boolean): Boolean = false

    /**
     * Apply a positive pitch offset in cents to a MIDI channel.
     * Implementations that do not support pitch bend may return false.
     */
    fun setPitchBend(channel: Int, cents: Int): Boolean = cents == 0

    /** Stop every sounding note on all channels. */
    fun allNotesOff()

    /** Current built-in reverb state. */
    fun isReverbEnabled(): Boolean = false

    /** Enable or disable the built-in reverb effect. */
    fun setReverbEnabled(enabled: Boolean) {}

    /** Current built-in chorus state. */
    fun isChorusEnabled(): Boolean = false

    /** Enable or disable the built-in chorus effect. */
    fun setChorusEnabled(enabled: Boolean) {}

    /** Release native resources. */
    fun release()
}

/**
 * Process-wide holder so UI widgets (CPiano, future instruments) share one engine.
 * The app installs a real implementation at startup; until then [NoOpAudioEngine] is used.
 */
object AudioEngineHolder {
    @Volatile
    var engine: AudioEngine = NoOpAudioEngine
}

/** Safe default before FluidSynth (or another backend) is wired. */
object NoOpAudioEngine : AudioEngine {
    override fun loadSoundFont(path: String): Boolean = false
    override fun setProgram(channel: Int, program: Int) {}
    override fun noteOn(channel: Int, midiNote: Int, velocity: Float) {}
    override fun noteOff(channel: Int, midiNote: Int) {}
    override fun setPitchBend(channel: Int, cents: Int): Boolean = cents == 0
    override fun allNotesOff() {}
    override fun release() {}
}
