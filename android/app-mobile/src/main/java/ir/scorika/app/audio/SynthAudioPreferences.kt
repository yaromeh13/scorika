package ir.scorika.app.audio

import android.content.Context
import dev.kotlinds.fluidsynthkmp.Interpolation

/** Persistent output settings for the shared FluidSynth engine. */
object SynthAudioPreferences {
    const val DEFAULT_SAMPLE_RATE = 44100
    const val DEFAULT_INTERPOLATION = Interpolation.NORMAL

    private const val PREF_NAME = "synth_audio_settings"
    private const val KEY_SAMPLE_RATE = "sample_rate"
    private const val KEY_INTERPOLATION = "interpolation"
    private const val KEY_SHOW_MEASURE_LINES = "show_measure_lines"
    private const val KEY_SHOW_TRACK_BAR_MEASURE_NUMBERS = "show_track_bar_measure_numbers"

    fun getSampleRate(context: Context): Int {
        val stored = prefs(context).getInt(KEY_SAMPLE_RATE, DEFAULT_SAMPLE_RATE)
        return if (stored == 48000) 48000 else DEFAULT_SAMPLE_RATE
    }

    fun setSampleRate(context: Context, sampleRate: Int) {
        require(sampleRate == 44100 || sampleRate == 48000)
        prefs(context).edit().putInt(KEY_SAMPLE_RATE, sampleRate).apply()
    }

    fun getInterpolation(context: Context): Int {
        val stored = prefs(context).getInt(KEY_INTERPOLATION, DEFAULT_INTERPOLATION)
        return when (stored) {
            Interpolation.FAST, Interpolation.HIGH -> stored
            else -> Interpolation.NORMAL
        }
    }

    fun setInterpolation(context: Context, interpolation: Int) {
        require(
            interpolation == Interpolation.FAST ||
                interpolation == Interpolation.NORMAL ||
                interpolation == Interpolation.HIGH
        )
        prefs(context).edit().putInt(KEY_INTERPOLATION, interpolation).apply()
    }

    fun getShowMeasureLines(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_MEASURE_LINES, false)

    fun setShowMeasureLines(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_MEASURE_LINES, enabled).apply()
    }

    fun getShowTrackBarMeasureNumbers(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_TRACK_BAR_MEASURE_NUMBERS, true)

    fun setShowTrackBarMeasureNumbers(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_TRACK_BAR_MEASURE_NUMBERS, enabled).apply()
    }

    fun reset(context: Context) {
        prefs(context).edit()
            .remove(KEY_SAMPLE_RATE)
            .remove(KEY_INTERPOLATION)
            .remove(KEY_SHOW_MEASURE_LINES)
            .remove(KEY_SHOW_TRACK_BAR_MEASURE_NUMBERS)
            .apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
}
