package ir.scorika.app.audio

import android.content.Context
import android.util.Log
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.audio.SoundFontStore
import ir.scorika.core.audio.SoundFontManager

/**
 * Starts the shared synth and loads the first available SoundFont
 * (bundled assets/soundfont or user downloads in filesDir/soundfonts).
 */
object AudioBootstrap {

    private const val TAG = "AudioBootstrap"

    @Synchronized
    fun init(context: Context) {
        val app = context.applicationContext
        SoundFontManager.clearSelection()
        val engine = FluidSynthAudioEngine(\n            sampleRate = SynthAudioPreferences.getSampleRate(app),\n            interpolation = SynthAudioPreferences.getInterpolation(app),\n        )
        AudioEngineHolder.engine = engine

        val entry = SoundFontStore.defaultOrNull(app)
        if (entry == null) {
            Log.w(TAG, "No .sf2 found in assets/$ASSET or ${SoundFontStore.USER_DIR_NAME}/")
            return
        }

        val ok = SoundFontManager.select(app, entry)
        Log.i(
            TAG,
            if (ok) "Default SoundFont ready: ${entry.displayName}"
            else "Failed to load default SoundFont: ${entry.displayName}"
        )
    }

    /**
     * Recreates the native player with a new output sample rate.
     * The currently selected SoundFont and effect states are retained.
     */
    @Synchronized
    fun applySampleRate(context: Context, sampleRate: Int): Boolean {
        if (sampleRate != 44100 && sampleRate != 48000) return false

        val app = context.applicationContext
        val oldEngine = AudioEngineHolder.engine as? FluidSynthAudioEngine
        if (oldEngine?.sampleRate == sampleRate) {
            SynthAudioPreferences.setSampleRate(app, sampleRate)
            return true
        }

        val selectedName = SoundFontManager.currentDisplayName
        val entry = selectedName?.let { SoundFontStore.resolveByDisplayName(app, it) }
            ?: SoundFontStore.defaultOrNull(app)

        val newEngine = runCatching { FluidSynthAudioEngine(sampleRate, interpolation) }
            .getOrElse {
                Log.e(TAG, "Could not create FluidSynth at $sampleRate Hz", it)
                return false
            }

        try {
            if (entry != null) {
                val path = SoundFontStore.resolveForLoad(app, entry)
                if (!newEngine.loadSoundFont(path)) {
                    newEngine.release()
                    return false
                }
            }

            newEngine.setReverbEnabled(oldEngine?.isReverbEnabled() == true)
            newEngine.setChorusEnabled(oldEngine?.isChorusEnabled() == true)

            // Publish the fully initialized engine before releasing the previous driver.
            AudioEngineHolder.engine = newEngine
            oldEngine?.release()
            SynthAudioPreferences.setSampleRate(app, sampleRate)

            Log.i(
                TAG,
                "FluidSynth output changed to $sampleRate Hz, interpolation=$interpolation" +
                    (entry?.let { " with ${it.displayName}" } ?: "")
            )
            return true
        } catch (t: Throwable) {
            Log.e(TAG, "Could not switch FluidSynth to $sampleRate Hz", t)
            newEngine.release()
            return false
        }
    }

    private const val ASSET = SoundFontStore.ASSET_DIR

    /** Switch to another SoundFont by exact file name (as shown in UI). */
    fun loadByDisplayName(context: Context, displayName: String): Boolean {
        return SoundFontManager.selectByDisplayName(context.applicationContext, displayName)
    }
}
