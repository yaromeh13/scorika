package ir.scorika.core.music

import ir.scorika.core.music.parser.MusicXmlParser
import ir.scorika.core.music.model.Rational
import ir.scorika.core.music.playback.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackPlanTest {
    private val xml = """
        <score-partwise><part-list><score-part id="P1"><part-name>Piano</part-name>
          <score-instrument id="I1"><instrument-name>Piano</instrument-name></score-instrument>
          <midi-instrument id="I1"><midi-program>1</midi-program></midi-instrument>
        </score-part></part-list><part id="P1"><measure number="1">
          <attributes><divisions>1</divisions><time><beats>4</beats><beat-type>4</beat-type></time><staves>2</staves></attributes>
          <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice><staff>1</staff></note>
          <backup><duration>1</duration></backup>
          <note><pitch><step>C</step><octave>3</octave></pitch><duration>1</duration><voice>5</voice><staff>2</staff></note>
        </measure></part></score-partwise>
    """.trimIndent()

    @Test fun userOverrideHasPriorityPerPlaybackTrack() {
        val plan = PlaybackPlanBuilder.build(
            MusicXmlParser().parse(xml),
            PlaybackRoutingConfig(trackSettings = mapOf(
                "P1:staff:1" to TrackSettings(
                    instrumentOverride = InstrumentOverride("custom.sf2", 0, 10, "User Flute")
                )
            ))
        )
        val upper = plan.tracks.single { it.track.id == "P1:staff:1" }
        val lower = plan.tracks.single { it.track.id == "P1:staff:2" }
        assertEquals("User Flute", upper.resolvedInstrument?.displayName)
        assertTrue(upper.resolvedInstrument?.selectedByUser == true)
        assertTrue(lower.resolvedInstrument?.selectedByUser == false)
    }

    @Test fun missingVelocityIsNotInvented() {
        val plan = PlaybackPlanBuilder.build(MusicXmlParser().parse(xml))
        assertEquals(2, plan.notes.size)
        assertEquals(4, plan.events.size)
        assertTrue(plan.notes.all { it.velocity16 == null })
    }
    @Test fun musicXmlVolumeMapsToMidiCc7() {
        assertEquals(100, MidiChannelVolume.fromMusicXml(Rational.fromDecimal("78.7402")))
        assertEquals(127, MidiChannelVolume.fromMusicXml(Rational.of(100)))
        assertEquals(0, MidiChannelVolume.fromMusicXml(Rational.ZERO))
    }

    @Test fun omittedMusicXmlVolumeKeepsFluidSynthDefaultAndTrackMultiplierApplies() {
        assertEquals(100, MidiChannelVolume.fromMusicXml(null))
        assertEquals(50, MidiChannelVolume.fromMusicXml(null, 0.5f))
        assertEquals(0, MidiChannelVolume.fromMusicXml(Rational.of(100), 0f))
    }

 
    @Test fun articulationsShortenOnlyPlaybackGateAndNeverBreakTies() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions></attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration><voice>1</voice>
                  <notations><articulations><staccato/></articulations></notations>
                </note>
                <note><pitch><step>D</step><octave>4</octave></pitch><duration>4</duration><voice>1</voice>
                  <notations><articulations><staccatissimo/></articulations></notations>
                </note>
                <note><pitch><step>E</step><octave>4</octave></pitch><duration>4</duration><voice>1</voice>
                  <tie type="start"/><notations><tied type="start"/><articulations><staccato/></articulations></notations>
                </note>
                <note><pitch><step>E</step><octave>4</octave></pitch><duration>4</duration><voice>1</voice>
                  <tie type="stop"/><notations><tied type="stop"/><articulations><staccato/></articulations></notations>
                </note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val plan = PlaybackPlanBuilder.build(MusicXmlParser().parse(source))
        assertEquals(listOf(4.0, 4.0, 4.0, 4.0), plan.notes.map { it.duration.quarterNotes.toDouble() })
        assertEquals(listOf(2.0, 1.0, 4.0, 4.0), plan.notes.map { it.playbackDuration.quarterNotes.toDouble() })
        val noteOffs = plan.events.filterIsInstance<PlaybackEvent.NoteOff>()
        assertEquals(listOf(2.0, 5.0, 12.0, 16.0), noteOffs.map { it.position.quarterNotes.toDouble() })
    }

}
