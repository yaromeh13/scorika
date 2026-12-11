package ir.scorika.core.music

import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.Rest
import ir.scorika.core.music.parser.MusicXmlParser
import ir.scorika.core.music.playback.PlaybackRouter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        assertEquals(2.0, notes[1].position.quarterNotes.toDouble(), 0.0001)
        assertEquals(61, notes[0].pitch?.midiKey())
        assertEquals(1, part.instruments.single().midiChannel)
        assertEquals(1, part.instruments.single().midiProgram)
        assertEquals(4.0, part.measures.single().duration.quarterNotes.toDouble(), 0.0001)
        assertTrue(score.source.originalXml.contains("DOCTYPE"))
    }

    @Test fun pianoPartUsesTwoIndependentDefaultTracks() {
        val tracks = PlaybackRouter.createDefaultTracks(MusicXmlParser().parse(xml))
        assertEquals(2, tracks.size)
        assertEquals(setOf(1), tracks[0].sources.single().staffNumbers)
        assertEquals(setOf(2), tracks[1].sources.single().staffNumbers)
    }
}
