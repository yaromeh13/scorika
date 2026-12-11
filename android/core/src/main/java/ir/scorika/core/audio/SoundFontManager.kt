package ir.scorika.core.audio

import android.content.Context

/**
 * Shared selection/loading coordinator for SoundFonts.
 * UI components call this API without depending on a particular instrument widget.
 */
object SoundFontManager {

    @Volatile
    var currentDisplayName: String? = null
        private set

    fun select(context: Context, entry: SoundFontEntry): Boolean {
        if (currentDisplayName == entry.displayName) return true
        val path = SoundFontStore.resolveForLoad(context.applicationContext, entry)
        val loaded = AudioEngineHolder.engine.loadSoundFont(path)
        if (loaded) currentDisplayName = entry.displayName
        return loaded
    }

    fun selectByDisplayName(context: Context, displayName: String): Boolean {
        val entry = SoundFontStore.resolveByDisplayName(context.applicationContext, displayName)
            ?: return false
        return select(context, entry)
    }

    fun clearSelection() {
        currentDisplayName = null
    }
}
