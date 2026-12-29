package ir.scorika.core.music

import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.MidiPitch
import ir.scorika.core.music.model.NoteStep
import ir.scorika.core.music.model.Pitch
import ir.scorika.core.music.model.Rest
import ir.scorika.core.music.model.Rational
import ir.scorika.core.music.parser.MusicXmlParser
import ir.scorika.core.music.layout.NotationLayoutEngine
import ir.scorika.core.music.playback.PlaybackRouter
import ir.scorika.core.music.playback.PlaybackPlanBuilder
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
                  <notations><articulations><staccato placement="above" default-x="12" default-y="18"/><accent/></articulations><ornaments><trill-mark/></ornaments>
                    <technical placement="above"><down-bow default-x="8" default-y="24"/><up-bow/><harmonic/><fingering>4</fingering></technical></notations>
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
        assertEquals("above", notes.first().notation.articulationMarks.first().placement)
        assertEquals(12f, notes.first().notation.articulationMarks.first().defaultX)
        assertEquals(18f, notes.first().notation.articulationMarks.first().defaultY)
        assertEquals(listOf("trill-mark"), notes.first().notation.ornaments)
        assertEquals(
            listOf("down-bow", "up-bow", "harmonic", "fingering"),
            notes.first().notation.technical.map { it.name }
        )
        assertEquals("4", notes.first().notation.technical.last().text)
        assertTrue(notes.first().notation.technical.all { it.placement == "above" })
        assertEquals(8f, notes.first().notation.technical.first().defaultX)
        assertEquals(24f, notes.first().notation.technical.first().defaultY)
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

    @Test fun parsesNonTraditionalStaffSpecificKeysCancellationAndOctaveOverrides() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Grand Staff</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><staves>2</staves>
                  <key>
                    <key-step>B</key-step><key-alter>-0.5</key-alter>
                    <key-accidental smufl="accidentalQuarterToneFlatStein">quarter-flat</key-accidental>
                    <key-step>F</key-step><key-alter>1.5</key-alter>
                    <key-octave number="1">5</key-octave>
                    <key-octave number="2">4</key-octave>
                  </key>
                  <key number="2"><cancel location="right">-2</cancel><fifths>3</fifths>
                    <key-octave number="1">3</key-octave>
                    <key-octave number="1" cancel="yes">4</key-octave>
                  </key>
                </attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice>
                  <accidental smufl="accidentalNatural">natural</accidental></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val measure = MusicXmlParser().parse(source).parts.single().measures.single()
        assertEquals(2, measure.keySignatures.size)
        assertEquals(1, measure.keySignatureChanges.size)
        assertEquals(2, measure.keySignatureChanges.single().changedSignatures.size)
        val custom = measure.keySignatures.single { it.staffNumber == null }
        assertEquals(2, custom.alterations.size)
        assertEquals(Rational.fromDecimal("-0.5"), custom.alterations[0].alter)
        assertEquals("accidentalQuarterToneFlatStein", custom.alterations[0].smuflGlyphName)
        assertEquals(5, custom.keyOctaves.single { it.number == 1 }.octave)
        assertEquals(4, custom.keyOctaves.single { it.number == 2 }.octave)

        val staffTwo = measure.keySignatures.single { it.staffNumber == 2 }
        assertEquals(3, staffTwo.fifths)
        assertEquals(-2, staffTwo.cancelFifths)
        assertEquals("right", staffTwo.cancelLocation)
        assertEquals(3, staffTwo.keyOctaves.single { !it.cancel }.octave)
        assertEquals(4, staffTwo.keyOctaves.single { it.cancel }.octave)

        val note = measure.elements.filterIsInstance<Note>().single()
        assertEquals("accidentalNatural", note.notation.accidentalSmufl)
    }

    @Test fun retainsMidMeasureKeySignatureChangesAtTheirMusicalPosition() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><key><fifths>1</fifths></key></attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
                <attributes><key><key-step>F</key-step><key-alter>-0.5</key-alter></key></attributes>
                <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val measure = MusicXmlParser().parse(source).parts.single().measures.single()
        assertEquals(1, measure.keySignatures.single().fifths)
        assertEquals(2, measure.keySignatureChanges.size)
        assertEquals(0.0, measure.keySignatureChanges.first().position.quarterNotes.toDouble(), 0.0001)
        assertEquals(1.0, measure.keySignatureChanges.last().position.quarterNotes.toDouble(), 0.0001)
        assertEquals(Rational.fromDecimal("-0.5"),
            measure.keySignatureChanges.last().signatures.single().alterations.single().alter)
    }

    @Test fun infersRequiredCancellationWhenChangingToCWithoutCancelElement() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><key><fifths>1</fifths></key></attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
              </measure>
              <measure number="2">
                <attributes><key><fifths>0</fifths><mode>major</mode></key></attributes>
                <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val measures = MusicXmlParser().parse(source).parts.single().measures
        assertEquals(0, measures[1].keySignatures.single().fifths)
        assertEquals(1, measures[1].keySignatures.single().cancelFifths)
    }

    @Test fun globalCKeyChangeCancelsDifferentTraditionalStaffKeysIndependently() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Grand Staff</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><staves>2</staves>
                  <key number="1"><fifths>1</fifths></key>
                  <key number="2"><fifths>-2</fifths></key>
                </attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice><staff>1</staff></note>
              </measure>
              <measure number="2">
                <attributes><key><fifths>0</fifths></key></attributes>
                <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice><staff>1</staff></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val second = MusicXmlParser().parse(source).parts.single().measures[1]
        assertEquals(1, second.keySignatures.size)
        assertEquals(3, second.keySignatureChanges.single().changedSignatures.size)
        assertEquals(1, second.keySignatureChanges.single().changedSignatures
            .single { it.staffNumber == 1 }.cancelFifths)
        assertEquals(-2, second.keySignatureChanges.single().changedSignatures
            .single { it.staffNumber == 2 }.cancelFifths)
    }

    @Test fun preservesFractionalAccidentalsAsMidiCents() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1"><attributes><divisions>1</divisions></attributes>
                <note><pitch><step>C</step><alter>0.5</alter><octave>4</octave></pitch>
                  <duration>1</duration><voice>1</voice></note>
                <note><pitch><step>D</step><alter>-0.5</alter><octave>4</octave></pitch>
                  <duration>1</duration><voice>1</voice></note>
                <note><pitch><step>C</step><alter>1</alter><octave>4</octave></pitch>
                  <duration>1</duration><voice>1</voice></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val pitches = MusicXmlParser().parse(source).parts.single().measures.single()
            .elements.filterIsInstance<Note>().mapNotNull { it.pitch }

        assertEquals(MidiPitch(60, 50), pitches[0].midiPitch())
        assertNull(pitches[0].midiKey())
        assertEquals(MidiPitch(61, 50), pitches[1].midiPitch())
        assertNull(pitches[1].midiKey())
        assertEquals(MidiPitch(61, 0), pitches[2].midiPitch())
        assertEquals(61, pitches[2].midiKey())
    }

    @Test fun pianoPartUsesTwoIndependentDefaultTracks() {
        val tracks = PlaybackRouter.createDefaultTracks(MusicXmlParser().parse(xml))
        assertEquals(2, tracks.size)
        assertEquals(setOf(1), tracks[0].sources.single().staffNumbers)
        assertEquals(setOf(2), tracks[1].sources.single().staffNumbers)
    }
    @Test fun parsesDynamicMarksAndWedgeMetadata() {
        val source = """
            <score-partwise><part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
            <part id="P1"><measure number="1"><attributes><divisions>2</divisions></attributes>
              <direction placement="below"><direction-type><dynamics default-x="4" default-y="-12"
                relative-x="2" relative-y="1" font-size="12pt" font-family="serif" font-style="italic"
                font-weight="bold" color="#336699"><ppp/><sfz/><other-dynamics>subito p</other-dynamics>
              </dynamics></direction-type><offset>1</offset><voice>1</voice><staff>1</staff></direction>
              <direction><direction-type><dynamics print-object="no"><fff/></dynamics></direction-type><staff>1</staff></direction>
              <direction><direction-type><wedge type="crescendo" number="2" spread="0" niente="yes"/></direction-type><staff>1</staff></direction>
              <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
              <direction><direction-type><wedge type="stop" number="2" spread="15"/></direction-type><staff>1</staff></direction>
            </measure></part></score-partwise>
        """.trimIndent()
        val score = MusicXmlParser().parse(source)
        assertEquals(listOf("ppp", "sfz", "other-dynamics", "fff"), score.dynamics.map { it.value })
        assertEquals(listOf("ppp", "sfz", "subito p", "fff"), score.dynamics.map { it.displayText })
        assertEquals(0.5, score.dynamics.first().position.quarterNotes.toDouble(), 0.0001)
        assertEquals("below", score.dynamics.first().placement)
        assertEquals(4f, score.dynamics.first().defaultX)
        assertEquals(16f, score.dynamics.first().fontSize)
        assertEquals("#336699", score.dynamics.first().color)
        assertTrue(score.dynamics.last().printObject.not())
        assertEquals(listOf("crescendo", "stop"), score.dynamicWedges.map { it.type })
        assertTrue(score.dynamicWedges.first().niente)
    }

    @Test fun keepsPickupAndMidScoreIncompleteMeasuresAtTheirActualDuration() {
        val source = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1">
                <measure number="1" implicit="yes">
                  <attributes><divisions>1</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                  <note><pitch><step>G</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
                </measure>
                <measure number="2">
                  <note><pitch><step>A</step><octave>4</octave></pitch><duration>4</duration><voice>1</voice></note>
                </measure>
                <measure number="3">
                  <note><pitch><step>B</step><octave>4</octave></pitch><duration>2</duration><voice>1</voice></note>
                </measure>
              </part>
            </score-partwise>
        """.trimIndent()

        val score = MusicXmlParser().parse(source)
        val measures = score.parts.single().measures

        assertEquals(1.0, measures[0].duration.quarterNotes.toDouble(), 0.0001)
        assertEquals(4.0, measures[0].nominalDuration?.quarterNotes?.toDouble(), 0.0001)
        assertTrue(measures[0].isImplicit)
        assertEquals(4.0, measures[1].duration.quarterNotes.toDouble(), 0.0001)
        assertEquals(2.0, measures[2].duration.quarterNotes.toDouble(), 0.0001)
        assertTrue(measures[2].isImplicit)
        assertEquals(1.0, measures[1].start.quarterNotes.toDouble(), 0.0001)
        assertEquals(5.0, measures[2].start.quarterNotes.toDouble(), 0.0001)

        val plan = PlaybackPlanBuilder.build(score)
        assertEquals(listOf(1.0, 4.0, 2.0), plan.playableBars.map { it.durationQuarter })
        assertEquals(listOf(0.0, 1.0, 5.0), plan.notes.map { it.position.quarterNotes.toDouble() })

        val layout = NotationLayoutEngine.layout(score)
        val widths = layout.measures.sortedBy { it.index }.map { it.right - it.left }
        assertTrue(widths[0] < widths[1])
        assertTrue(widths[2] < widths[1])
    }

}
