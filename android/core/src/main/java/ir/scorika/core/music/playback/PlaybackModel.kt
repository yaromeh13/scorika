package ir.scorika.core.music.playback

import ir.scorika.core.music.model.SourceInstrument
import ir.scorika.core.music.model.Rational
import kotlin.math.roundToInt

data class TrackSource(val partId: String, val staffNumbers: Set<Int>)
data class PlaybackTrack(
    val id: String,
    val name: String,
    val sources: List<TrackSource>,
    val sourceInstrument: SourceInstrument?,
)
data class InstrumentOverride(
    val soundFontId: String?,
    val bank: Int,
    val program: Int,
    val presetName: String? = null,
) {
    init { require(bank in 0..16383); require(program in 0..127) }
}
data class TrackSettings(
    val instrumentOverride: InstrumentOverride? = null,
    val volume: Float = 1f,
    val pan: Float = 0f,
    val muted: Boolean = false,
    val solo: Boolean = false,
) {
    init { require(volume in 0f..1f); require(pan in -1f..1f) }
}
data class PlaybackRoutingConfig(
    /** Explicit routing replaces automatic default routing when non-empty. */
    val explicitTracks: List<PlaybackTrack> = emptyList(),
    val trackSettings: Map<String, TrackSettings> = emptyMap(),
)
data class ResolvedInstrument(
    val soundFontId: String?,
    val bank: Int,
    val program: Int,
    val displayName: String?,
    val selectedByUser: Boolean,
)

object InstrumentResolver {
    /** User override always wins; source metadata remains untouched in the Score Model. */
    fun resolve(source: SourceInstrument?, override: InstrumentOverride?): ResolvedInstrument? {
        if (override != null) return ResolvedInstrument(
            override.soundFontId, override.bank, override.program, override.presetName, true
        )
        source ?: return null
        val program = source.midiProgram?.minus(1)?.takeIf { it in 0..127 } ?: return null
        return ResolvedInstrument(null, 0, program, source.name, false)
    }
}


/**
 * Converts MusicXML's instrument volume percentage to MIDI channel volume (CC7).
 * FluidSynth's standard channel default is 100/127, so omitted MusicXML volume
 * preserves that default instead of assuming full-scale 127.
 */
object MidiChannelVolume {
    const val DEFAULT_CC7 = 100

    fun fromMusicXml(volumePercent: Rational?, trackMultiplier: Float = 1f): Int {
        val sourceCc7 = volumePercent
            ?.toDouble()
            ?.coerceIn(0.0, 100.0)
            ?.times(127.0 / 100.0)
            ?: DEFAULT_CC7.toDouble()
        return (sourceCc7 * trackMultiplier.coerceIn(0f, 1f))
            .roundToInt()
            .coerceIn(0, 127)
    }
}
