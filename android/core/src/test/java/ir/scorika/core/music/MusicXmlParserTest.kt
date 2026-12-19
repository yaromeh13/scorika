package ir.scorika.core.music

import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.Rest
import ir.scorika.core.music.parser.MusicXmlParser
import ir.scorika.core.music.playback.PlaybackRouter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class MusicXmlParserTest {
    private val xml = """
        <?xml version="1.0"?>
        <!DOCTYPE score-partwise PUBLIC "-//Recordare//DTD MusicXML 4.0 Partwise//EN"
          "http://www.musicxml.org/dtds/partwise.dtd">
        <score-partwise version="4.0">
          <part-list><score-part id="P1"><part-name>Piano</part-name>
            <score-instrument id="I1"><instrument-name>Acoustic Grand Piano</instrument-name>
              <instrument-sound>keyboard.piano</instrument-sound></score-instrument>
            <midi-instrument id="I1"><midi-channel>1</midi-channel><midi-program>1</midi-program></midi-instrument>
          </score-part></part-list>
          <part id="P1"><measure number="1">
            <attributes><divisions>2</divisions><time><beats>4</beats><beat-type>4</beat-type></time><staves>2</staves></attributes>
            <note><pitch><step>C</step><alter>1</alter><octave>4</octave></pitch><duration>2</duration><voice>1</voice><staff>1</staff></note>
            <note><rest/><duration>2</duration><voice>1</voice><staff>1</staff></note>
            <backup><duration>4</duration></backup>
            <note><pitch><step>C</step><octave>3</octave></pitch><duration>4</duration><voice>5</voice><staff>2</staff></note>
          </measure></part>
        </score-partwise>
    """.trimIndent()

    @Test fun parsesBackupCursorAndGrandStaff() {
        val score = MusicXmlParser().parse(xml)
        val part = score.parts.single()
        val notes = part.measures.single().elements.filterIsInstance<Note>()
        val rests = part.measures.single().elements.filterIsInstance<Rest>()
        assertEquals(2, part.staves.size)
        assertEquals(2, notes.size)
        assertEquals(1, rests.size)
        assertEquals(0.0, notes[0].position.quarterNotes.toDouble(), 0.0001)
        assertEquals(0.0, notes[1].position.quarterNotes.toDouble(), 0.0001)
        assertEquals(61, notes[0].pitch?.midiKey())
        assertEquals(1, part.instruments.single().midiChannel)
        assertEquals(1, part.instruments.single().midiProgram)
        assertEquals(4.0, part.measures.single().duration.quarterNotes.toDouble(), 0.0001)
        assertTrue(score.source.originalXml.contains("DOCTYPE"))
    }

    @Test fun parsesBeamStemAndBarlineEngravingMetadata() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions></attributes>
                <note><pitch><step>G</step><octave>4</octave></pitch><duration>1</duration>
                  <voice>1</voice><stem>down</stem><beam number="1">begin</beam>
                  <notations><articulations><staccato/><accent/></articulations><ornaments><trill-mark/></ornaments></notations>
                </note>
                <note><pitch><step>A</step><octave>4</octave></pitch><duration>1</duration>
                  <voice>1</voice><stem>down</stem><beam number="1">end</beam></note>
                <direction><direction-type><metronome><beat-unit>half</beat-unit>
                  <beat-unit-dot/><per-minute>60</per-minute></metronome><dynamics><mf/></dynamics>
                </direction-type></direction>
                <barline location="right"><bar-style>light-heavy</bar-style>
                  <repeat direction="backward" times="3"/>
                  <ending number="1" type="start"/>
                </barline>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val score = MusicXmlParser().parse(source)
        val notes = score.parts.single().measures.single().elements.filterIsInstance<Note>()
        assertEquals("down", notes.first().notation.stemDirection)
        assertEquals("begin", notes.first().notation.beams.single().value)
        assertEquals(listOf("staccato", "accent"), notes.first().notation.articulations)
        assertEquals(listOf("trill-mark"), notes.first().notation.ornaments)
        assertEquals(180.0, score.tempoChanges.single().beatsPerMinute.toDouble(), 0.0001)
        assertEquals("mf", score.dynamics.single().value)
        val barline = score.parts.single().measures.single().barlines.single()
        assertEquals("light-heavy", barline.style)
        assertEquals("backward", barline.repeatDirection)
        assertEquals(3, barline.repeatTimes)
        assertEquals("1", barline.endingNumber)
        assertEquals(1, score.repeats.size)
    }

    @Test fun parsesMusicXmlRestDisplayStepAndOctave() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1"><attributes><divisions>1</divisions></attributes>
                <note><rest><display-step>A</display-step><display-octave>4</display-octave></rest>
                  <duration>1</duration><voice>1</voice></note>
                <note><rest><display-step>C</display-step></rest><duration>1</duration><voice>1</voice></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val rests = MusicXmlParser().parse(source).parts.single().measures.single().elements.filterIsInstance<Rest>()
        assertEquals(2, rests.size)
        assertEquals(ir.scorika.core.music.model.NoteStep.A, rests[0].displayPitch?.step)
        assertEquals(4, rests[0].displayPitch?.octave)
        // OSMD also treats an incomplete pair as no explicit rest pitch.
        assertNull(rests[1].displayPitch)
    }

    @Test fun pianoPartUsesTwoIndependentDefaultTracks() {
        val tracks = PlaybackRouter.createDefaultTracks(MusicXmlParser().parse(xml))
        assertEquals(2, tracks.size)
        assertEquals(setOf(1), tracks[0].sources.single().staffNumbers)
        assertEquals(setOf(2), tracks[1].sources.single().staffNumbers)
    }
}
