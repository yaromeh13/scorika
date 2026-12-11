package ir.scorika.app.audio

import android.content.Context
import dev.kotlinds.fluidsynthkmp.Interpolation

/** Persistent output settings for the shared FluidSynth engine. */
object SynthAudioPreferences {
    const val DEFAULT_SAMPLE_RATE = 44100
    val DEFAULT_INTERPOLATION = Interpolation.NORMAL

    private const val PREF_NAME = "synth_audio_settings"
    private const val KEY_SAMPLE_RATE = "sample_rate"
    private const val KEY_INTERPOLATION = "interpolation"

    fun getSampleRate(context: Context): Int {
        val stored = prefs(context).getInt(KEY_SAMPLE_RATE, DEFAULT_SAMPLE_RATE)
        return if (stored == 48000) 48000 else DEFAULT_SAMPLE_RATE
    }

    fun setSampleRate(context: Context, sampleRate: Int) {
        require(sampleRate == 44100 || sampleRate == 48000)
        prefs(context).edit().putInt(KEY_SAMPLE_RATE, sampleRate).apply()
    }

    fun getInterpolation(context: Context): Interpolation {
        return when (prefs(context).getString(KEY_INTERPOLATION, null)) {
            "FAST" -> Interpolation.FAST
            "HIGH" -> Interpolation.HIGH
            else -> Interpolation.NORMAL
        }
    }

    fun setInterpolation(context: Context, interpolation: Interpolation) {
        prefs(context).edit().putString(KEY_INTERPOLATION, interpolation.name).apply()
    }

    fun reset(context: Context) {
        prefs(context).edit()
            .remove(KEY_SAMPLE_RATE)
            .remove(KEY_INTERPOLATION)
            .apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
}
