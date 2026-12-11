package ir.scorika.app.audio

import android.content.Context

/** Persistent output sample-rate preference for the shared FluidSynth engine. */
object SynthAudioPreferences {
    const val DEFAULT_SAMPLE_RATE = 44100
    private const val PREF_NAME = "synth_audio_settings"
    private const val KEY_SAMPLE_RATE = "sample_rate"

    fun getSampleRate(context: Context): Int {
        val stored = context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_SAMPLE_RATE, DEFAULT_SAMPLE_RATE)
        return if (stored == 48000) 48000 else DEFAULT_SAMPLE_RATE
    }

    fun setSampleRate(context: Context, sampleRate: Int) {
        require(sampleRate == 44100 || sampleRate == 48000)
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SAMPLE_RATE, sampleRate)
            .apply()
    }

    fun reset(context: Context) {
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_SAMPLE_RATE)
            .apply()
    }
}
