package ir.scorika.core.music.model

import java.math.BigInteger

data class Score(
    val id: String,
    val title: String?,
    val parts: List<Part>,
    val tempoChanges: List<TempoChange>,
    val repeats: List<RepeatInstruction>,
    val source: ScoreSource,
    val diagnostics: List<ScoreDiagnostic> = emptyList(),
    val dynamics: List<DynamicMark> = emptyList(),
    val dynamicWedges: List<DynamicWedgeMark> = emptyList(),
)
data class Part(
    val id: String,
    val name: String,
    val abbreviation: String?,
    val instruments: List<SourceInstrument>,
    val staves: List<Staff>,
    val voices: List<Voice>,
    val measures: List<Measure>,
)
data class Staff(val number: Int, val clefChanges: List<ClefChange>)
data class Voice(val id: String, val staffNumber: Int)
data class Measure(
    val id: String,
    val number: String,
    val index: Int,
    val start: MusicalPosition,
    val duration: MusicalDuration,
    val timeSignature: TimeSignature?,
    val keySignature: KeySignature?,
    val elements: List<ScoreElement>,
    val barlines: List<BarlineMark> = emptyList(),
    /** All active MusicXML key signatures; an unnumbered signature applies to every staff. */
    val keySignatures: List<KeySignature> = emptyList(),
    val keySignatureChanges: List<KeySignatureChange> = emptyList(),
    /** Nominal bar length from the active time signature; distinct from actual duration. */
    val nominalDuration: MusicalDuration? = null,
    /** MusicXML implicit measure, including short measures inferred from their contents. */
    val isImplicit: Boolean = false,
)

sealed interface ScoreElement {
    val id: String
    val partId: String
    val measureId: String
    val staffNumber: Int
    val voiceId: String
    val position: MusicalPosition
    val duration: MusicalDuration
}
data class Note(
    override val id: String,
    override val partId: String,
    override val measureId: String,
    override val staffNumber: Int,
    override val voiceId: String,
    override val position: MusicalPosition,
    override val duration: MusicalDuration,
    val pitch: Pitch?,
    val chordGroupId: String?,
    val sourceInstrumentId: String?,
    val notation: NoteNotation,
) : ScoreElement
data class Rest(
    override val id: String,
    override val partId: String,
    override val measureId: String,
    override val staffNumber: Int,
    override val voiceId: String,
    override val position: MusicalPosition,
    override val duration: MusicalDuration,
    val measureRest: Boolean,
    val dots: Int,
    /** Optional MusicXML rest position from rest/display-step + display-octave. */
    val displayPitch: Pitch? = null,
) : ScoreElement

enum class NoteStep { C, D, E, F, G, A, B }
data class MidiPitch(val key: Int, val cents: Int) {
    init {
        require(key in 0..127)
        require(cents in 0..99)
    }
}

data class Pitch(
    val step: NoteStep,
    val octave: Int,
    val alter: Rational = Rational.ZERO,
    val accidental: String? = null,
) {
    private fun semitoneValue(): Rational {
        val natural = when (step) {
            NoteStep.C -> 0; NoteStep.D -> 2; NoteStep.E -> 4; NoteStep.F -> 5
            NoteStep.G -> 7; NoteStep.A -> 9; NoteStep.B -> 11
        }
        return Rational.of(12L * (octave + 1L) + natural) + alter
    }

    /** Integer MIDI key, retained for callers that require an exact semitone. */
    fun midiKey(): Int? {
        val value = semitoneValue()
        if (value.denominator != BigInteger.ONE ||
            value.numerator < BigInteger.ZERO ||
            value.numerator > BigInteger.valueOf(127)
        ) return null
        return value.numerator.toInt()
    }

    /**
     * MIDI key plus a positive cent offset, matching OSMD's floor(key)+cents
     * normalization. One cent is the smallest pitch unit sent to FluidSynth.
     */
    fun midiPitch(): MidiPitch? {
        val value = semitoneValue()
        val quotientAndRemainder = value.numerator.divideAndRemainder(value.denominator)
        val floorKey = if (value.numerator.signum() < 0 && quotientAndRemainder[1] != BigInteger.ZERO) {
            quotientAndRemainder[0] - BigInteger.ONE
        } else {
            quotientAndRemainder[0]
        }
        if (floorKey < BigInteger.ZERO || floorKey > BigInteger.valueOf(127)) return null
        val key = floorKey.toInt()
        val fraction = value - Rational.of(floorKey, BigInteger.ONE)
        val cents = (fraction.toDouble() * 100.0).toInt().coerceIn(0, 99)
        return MidiPitch(key, cents)
    }
}
data class NoteNotation(
    val noteType: String?,
    val dots: Int,
    val accidental: String?,
    val ties: Set<String>,
    val grace: Boolean,
    val stemDirection: String? = null,
    val beams: List<BeamMark> = emptyList(),
    val notehead: String? = null,
    val articulations: List<String> = emptyList(),
    val ornaments: List<String> = emptyList(),
    /** Optional SMuFL override from the MusicXML accidental element. */
    val accidentalSmufl: String? = null,
    /** Bowing and other MusicXML technical marks, including their explicit placement. */
    val technical: List<TechnicalMark> = emptyList(),
    /** Full MusicXML articulation data used by the native engraving renderer. */
    val articulationMarks: List<NotationMark> = emptyList(),
    /** Full MusicXML ornament data used by the native engraving renderer. */
    val ornamentMarks: List<NotationMark> = emptyList(),
)

data class NotationMark(
    val name: String,
    val placement: String? = null,
    val defaultX: Float? = null,
    val defaultY: Float? = null,
    val relativeX: Float? = null,
    val relativeY: Float? = null,
    val smuflGlyphName: String? = null,
    val printObject: Boolean = true,
)

data class TechnicalMark(
    val name: String,
    val placement: String? = null,
    val defaultX: Float? = null,
    val defaultY: Float? = null,
    val relativeX: Float? = null,
    val relativeY: Float? = null,
    val smuflGlyphName: String? = null,
    val printObject: Boolean = true,
    /** Text content for MusicXML technical marks such as fingering numbers. */
    val text: String? = null,
)

data class BeamMark(val number: Int, val value: String)

data class DynamicMark(
    val partId: String,
    val position: MusicalPosition,
    val staffNumber: Int,
    val value: String,
    val displayText: String = value,
    val placement: String? = null,
    val defaultX: Float? = null,
    val defaultY: Float? = null,
    val relativeX: Float? = null,
    val relativeY: Float? = null,
    val fontSize: Float? = null,
    val fontFamily: String? = null,
    val fontStyle: String? = null,
    val fontWeight: String? = null,
    val color: String? = null,
    val printObject: Boolean = true,
    val voice: String? = null,
)

data class DynamicWedgeMark(
    val partId: String,
    val position: MusicalPosition,
    val staffNumber: Int,
    val type: String,
    val number: Int = 1,
    val spread: Float? = null,
    val niente: Boolean = false,
    val lineType: String? = null,
    val placement: String? = null,
    val defaultX: Float? = null,
    val defaultY: Float? = null,
    val relativeX: Float? = null,
    val relativeY: Float? = null,
    val printObject: Boolean = true,
)

data class BarlineMark(
    val location: String,
    val style: String?,
    val repeatDirection: String? = null,
    val repeatTimes: Int? = null,
    val endingNumber: String? = null,
    val endingType: String? = null,
)
data class SourceInstrument(
    val id: String,
    val name: String?,
    val sound: String?,
    /** MusicXML channel is 1..16; it is not a UMP channel index. */
    val midiChannel: Int?,
    /** MusicXML program is conventionally 1..128. */
    val midiProgram: Int?,
    val volumePercent: Rational?,
    val pan: Rational?,
)
data class ClefChange(
    val position: MusicalPosition,
    val sign: String,
    val line: Int?,
    val octaveChange: Int,
)
data class TimeSignature(val beats: Int, val beatType: Int) {
    fun measureLength() = MusicalDuration(Rational.of(beats.toLong() * 4L, beatType.toLong()))
}
data class KeySignature(
    /** Traditional circle-of-fifths value. Zero for non-traditional signatures. */
    val fifths: Int,
    val mode: String?,
    val staffNumber: Int? = null,
    val alterations: List<KeySignatureAlteration> = emptyList(),
    val cancelFifths: Int? = null,
    val cancelLocation: String? = null,
    val keyOctaves: List<KeySignatureOctave> = emptyList(),
    val printObject: Boolean = true,
)
data class KeySignatureAlteration(
    val step: NoteStep,
    val alter: Rational,
    val accidental: String? = null,
    val smuflGlyphName: String? = null,
)
data class KeySignatureOctave(
    val number: Int,
    val octave: Int,
    val cancel: Boolean = false,
)
data class KeySignatureChange(
    val position: MusicalPosition,
    /** Complete active signature state after this change. */
    val signatures: List<KeySignature>,
    /** Only the key elements changed by this attributes block. */
    val changedSignatures: List<KeySignature> = signatures,
)
data class TempoChange(val position: MusicalPosition, val beatsPerMinute: Rational)
data class RepeatInstruction(val measureId: String, val direction: String, val times: Int?)
data class ScoreSource(val format: String, val originalXml: String)
data class ScoreDiagnostic(val code: String, val message: String, val sourcePath: String? = null)
