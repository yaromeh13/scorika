package ir.scorika.app.ui

import android.content.Context

/** Mobile preference controlling automatic playback after a MusicXML score is loaded. */
object MusicXmlAutoPlayPreferences {
    private const val PREF_NAME = "mobile_playback_settings"
    // Keep the existing key so the user's previous Auto-play choice is preserved.
    private const val KEY_MUSICXML_AUTO_PLAY = "audio_auto_play"
    private const val DEFAULT_ENABLED = true

    fun isEnabled(context: Context): Boolean = context.applicationContext
        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_MUSICXML_AUTO_PLAY, DEFAULT_ENABLED)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MUSICXML_AUTO_PLAY, enabled).apply()
    }

    fun reset(context: Context) {
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().remove(KEY_MUSICXML_AUTO_PLAY).apply()
    }
}
