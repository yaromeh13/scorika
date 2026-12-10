package ir.hamrahang.app.audio

import android.content.Context
import android.util.Log
import ir.hamrahang.core.audio.AudioEngineHolder
import ir.hamrahang.core.audio.SoundFontStore

/**
 * Starts the shared synth and loads the first available SoundFont
 * (bundled assets/soundfont or user downloads in filesDir/soundfonts).
 */
object AudioBootstrap {

    private const val TAG = "AudioBootstrap"

    fun init(context: Context) {
        val app = context.applicationContext
        val engine = FluidSynthAudioEngine()
        AudioEngineHolder.engine = engine

        val entry = SoundFontStore.defaultOrNull(app)
        if (entry == null) {
            Log.w(TAG, "No .sf2 found in assets/$ASSET or ${SoundFontStore.USER_DIR_NAME}/")
            return
        }

        val ok = engine.loadSoundFont(entry.absolutePath)
        Log.i(
            TAG,
            if (ok) "Default SoundFont ready: ${entry.displayName}"
            else "Failed to load default SoundFont: ${entry.displayName}"
        )
    }

    private const val ASSET = SoundFontStore.ASSET_DIR

    /** Switch to another SoundFont by exact file name (as shown in UI). */
    fun loadByDisplayName(context: Context, displayName: String): Boolean {
        val entry = SoundFontStore.resolveByDisplayName(context.applicationContext, displayName)
            ?: return false
        return AudioEngineHolder.engine.loadSoundFont(entry.absolutePath)
    }
}
