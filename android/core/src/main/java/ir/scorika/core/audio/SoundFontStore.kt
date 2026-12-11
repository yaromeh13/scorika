package ir.scorika.core.audio

import android.content.Context
import java.io.File

/**
 * SoundFonts live on disk / assets, not in the database.
 *
 * Bundled defaults: assets/soundfont/ (all .sf2 files)
 * User downloads: filesDir/soundfonts/ (all .sf2 files)
 *
 * Display name = the file name as stored (e.g. "YAMAHA DX7Piano.sf2").
 */
data class SoundFontEntry(
    /** Name shown in UI (exact file name). */
    val displayName: String,
    /** Absolute path usable by FluidSynth after [SoundFontStore.resolveAssetToCache]. */
    val absolutePath: String,
    val isBundled: Boolean,
)

object SoundFontStore {

    const val ASSET_DIR = "soundfont"
    const val USER_DIR_NAME = "soundfonts"

    /** Folder where user-downloaded SF2 files are stored. */
    fun userDir(context: Context): File =
        File(context.filesDir, USER_DIR_NAME).also { if (!it.exists()) it.mkdirs() }

    /**
     * All available SoundFonts: bundled assets + user folder.
     * Sorted by display name; user files win if names collide after copy.
     */
    fun listAll(context: Context): List<SoundFontEntry> {
        val result = linkedMapOf<String, SoundFontEntry>()

        // Bundled assets (may need copy to a real path before load)
        runCatching {
            val names = context.assets.list(ASSET_DIR) ?: emptyArray()
            for (name in names) {
                if (!name.endsWith(".sf2", ignoreCase = true)) continue
                val path = File(context.cacheDir, "$ASSET_DIR/$name").absolutePath
                result[name] = SoundFontEntry(
                    displayName = name,
                    absolutePath = path,
                    isBundled = true,
                )
            }
        }

        // User downloads
        val user = userDir(context)
        user.listFiles()?.forEach { file ->
            if (file.isFile && file.name.endsWith(".sf2", ignoreCase = true)) {
                result[file.name] = SoundFontEntry(
                    displayName = file.name,
                    absolutePath = file.absolutePath,
                    isBundled = false,
                )
            }
        }

        return result.values.sortedBy { it.displayName.lowercase() }
    }

    /** Prefer a piano preset as the initial instrument when one is available. */
    fun defaultOrNull(context: Context): SoundFontEntry? {
        val entries = listAll(context)
        return entries.firstOrNull { it.displayName.contains("piano", ignoreCase = true) }
            ?: entries.firstOrNull()
    }

    /**
     * Copy an asset SF2 into cache so FluidSynth can open a real file path.
     * Idempotent: skips if already present with same size.
     */
    fun resolveAssetToCache(context: Context, fileName: String): String {
        val outDir = File(context.cacheDir, ASSET_DIR).also { it.mkdirs() }
        val out = File(outDir, fileName)
        val assetPath = "$ASSET_DIR/$fileName"
        runCatching {
            context.assets.open(assetPath).use { input ->
                val assetSize = input.available().toLong()
                if (out.exists() && out.length() == assetSize && assetSize > 0L) {
                    return out.absolutePath
                }
            }
            context.assets.open(assetPath).use { input ->
                out.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return out.absolutePath
    }

    /** Resolve a bundled asset lazily, copying only the selected SF2 into cache. */
    fun resolveForLoad(context: Context, entry: SoundFontEntry): String =
        if (entry.isBundled) resolveAssetToCache(context.applicationContext, entry.displayName)
        else entry.absolutePath

    fun resolveByDisplayName(context: Context, displayName: String): SoundFontEntry? =
        listAll(context).find { it.displayName == displayName }
}
