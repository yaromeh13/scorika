package ir.scorika.core.music

import ir.scorika.core.music.layout.NotationLayoutEngine
import ir.scorika.core.music.parser.MusicXmlParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotationLayoutTest {
    @Test fun layoutKeepsStableScoreElementIdsForHitTesting() {
        val xml = """
            <score-partwise><part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
            <part id="P1"><measure number="1"><attributes><divisions>1</divisions>
            <time><beats>4</beats><beat-type>4</beat-type></time></attributes>
            <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
            </measure></part></score-partwise>
        """.trimIndent()
        val score = MusicXmlParser().parse(xml)
        val layout = NotationLayoutEngine.layout(score)
        val element = layout.elements.single()
        assertNotNull(layout.hitTest(element.centerX, element.centerY))
        assertEquals(score.parts.single().measures.single().elements.single().id,
            layout.hitTest(element.centerX, element.centerY))
    }
    @Test fun spacingExpandsForDenseMeasuresAndKeepsLinearOrder() {
        val xml = """
            <score-partwise><part-list><score-part id="P1"><part-name>Piano</part-name></score-part></part-list>
            <part id="P1">
              <measure number="1"><attributes><divisions>1</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration></note>
                <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration></note>
                <note><pitch><step>E</step><octave>4</octave></pitch><duration>1</duration></note>
                <note><pitch><step>F</step><octave>4</octave></pitch><duration>1</duration></note>
              </measure>
              <measure number="2"><attributes><divisions>4</divisions></attributes>
                ${(1..16).joinToString("") { "<note><pitch><step>C</step><octave>5</octave></pitch><duration>1</duration></note>" }}
              </measure>
            </part></score-partwise>
        """.trimIndent()
        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        assertEquals(2, layout.measures.size)
        assertTrue(layout.measures[1].right - layout.measures[1].left >
            layout.measures[0].right - layout.measures[0].left)
        assertTrue(layout.elements.zipWithNext().all { (a, b) -> a.centerX <= b.centerX })
    }

    @Test fun accidentalAndDotModifiersReserveHorizontalSpace() {
        fun adjacentEventGap(decorated: Boolean): Float {
            val modifier = if (decorated) "<dot/><accidental>sharp</accidental>" else ""
            val xml = """
                <score-partwise>
                  <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
                  <part id="P1">
                    <measure number="1">
                      <attributes><divisions>16</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                      <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration>$modifier</note>
                      <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration></note>
                    </measure>
                  </part>
                </score-partwise>
            """.trimIndent()
            val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
            return layout.elements[1].centerX - layout.elements[0].centerX
        }

        assertTrue(adjacentEventGap(decorated = true) > adjacentEventGap(decorated = false))
    }

    @Test fun denseAccidentalChordReservesMoreSpaceThanOneAccidental() {
        fun nextEventGap(chordAccidentals: Int): Float {
            val chord = buildString {
                repeat(chordAccidentals) { index ->
                    val step = listOf("C", "E", "G")[index]
                    append("<note><pitch><step>$step</step><octave>4</octave></pitch>" +
                        "<duration>1</duration><voice>1</voice>" +
                        (if (index == 0) "" else "<chord/>") +
                        "<accidental>sharp</accidental></note>")
                }
            }
            val xml = """
                <score-partwise>
                  <part-list><score-part id="P1"><part-name>Piano</part-name></score-part></part-list>
                  <part id="P1"><measure number="1">
                    <attributes><divisions>4</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                    $chord
                    <note><pitch><step>A</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
                  </measure></part>
                </score-partwise>
            """.trimIndent()
            val elements = NotationLayoutEngine.layout(MusicXmlParser().parse(xml)).elements
            return elements.last().centerX - elements.first().centerX
        }
        assertTrue(nextEventGap(3) > nextEventGap(1))
    }

    @Test fun midMeasureKeyChangeReceivesItsOwnEventOffset() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><key><fifths>0</fifths></key></attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
                <attributes><key><key-step>F</key-step><key-alter>1</key-alter></key></attributes>
                <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val measure = NotationLayoutEngine.layout(MusicXmlParser().parse(xml)).measures.single()
        assertTrue(measure.eventOffsets.containsKey(ir.scorika.core.music.model.Rational.of(1)))
        assertEquals(2, measure.keySignatureChanges.size)
    }

    @Test fun customAndStaffSpecificKeySignaturesReachTheRenderedLayout() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Grand Staff</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><staves>2</staves>
                  <key><key-step>B</key-step><key-alter>-0.5</key-alter></key>
                  <key number="2"><fifths>3</fifths></key>
                </attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><staff>1</staff></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val measure = NotationLayoutEngine.layout(MusicXmlParser().parse(xml)).measures.single()
        assertEquals(2, measure.keySignatures.size)
        assertTrue(measure.showKeySignature)
        assertTrue(measure.prefixWidth > 58f)
    }

    @Test fun contentHeightUsesRenderedExtentsInsteadOfTrailingPartSpacing() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions></attributes>
                <note><pitch><step>E</step><octave>4</octave></pitch><duration>1</duration></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        val lastStaffBottom = layout.staffs.maxOf { it.top + 40f }
        val noteStemExtent = layout.elements.maxOf { it.centerY + 36f }
        assertTrue(layout.contentHeight >= maxOf(lastStaffBottom, noteStemExtent) + 24f)
        assertTrue(layout.contentHeight < 172f)
    }

    @Test fun notePositionsRespectTrebleAndBassClefLines() {
        val xml = """
            <score-partwise><part-list><score-part id="P1"><part-name>Piano</part-name></score-part></part-list>
            <part id="P1"><measure number="1">
              <attributes><divisions>1</divisions><staves>2</staves>
                <clef number="1"><sign>G</sign><line>2</line></clef>
                <clef number="2"><sign>F</sign><line>4</line></clef>
              </attributes>
              <note><pitch><step>E</step><octave>4</octave></pitch><duration>1</duration><staff>1</staff></note>
              <backup><duration>1</duration></backup>
              <note><pitch><step>F</step><octave>3</octave></pitch><duration>1</duration><staff>2</staff></note>
            </measure></part></score-partwise>
        """.trimIndent()
        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        val treble = layout.elements.first()
        val bass = layout.elements.last()
        val trebleStaff = layout.staffs.first { it.staffNumber == 1 }
        val bassStaff = layout.staffs.first { it.staffNumber == 2 }
        assertEquals(trebleStaff.top + 40f, treble.centerY, 0.001f)
        assertEquals(bassStaff.top + 10f, bass.centerY, 0.001f)
    }

    @Test fun restDisplayPitchUsesActiveStaffClefAndClefLine() {
        val xml = """
            <score-partwise><part-list><score-part id="P1"><part-name>Piano</part-name></score-part></part-list>
            <part id="P1"><measure number="1">
              <attributes><divisions>1</divisions><staves>2</staves>
                <clef number="1"><sign>G</sign><line>2</line></clef>
                <clef number="2"><sign>F</sign><line>4</line></clef>
              </attributes>
              <note><rest><display-step>E</display-step><display-octave>4</display-octave></rest>
                <duration>1</duration><voice>1</voice><staff>1</staff></note>
              <backup><duration>1</duration></backup>
              <note><rest><display-step>F</display-step><display-octave>3</display-octave></rest>
                <duration>1</duration><voice>5</voice><staff>2</staff></note>
            </measure></part></score-partwise>
        """.trimIndent()
        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        val trebleStaff = layout.staffs.first { it.staffNumber == 1 }
        val bassStaff = layout.staffs.first { it.staffNumber == 2 }
        assertEquals(trebleStaff.top + 40f, layout.elements[0].centerY, 0.001f)
        assertEquals(bassStaff.top + 10f, layout.elements[1].centerY, 0.001f)
    }

    @Test fun measureNumbersOmitTheDefaultFirstNumberAndShowEveryFollowingMeasure() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1">
                <measure number="1">
                  <attributes><divisions>1</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                  <note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note>
                </measure>
                <measure number="2">
                  <note><pitch><step>D</step><octave>4</octave></pitch><duration>4</duration></note>
                </measure>
                <measure number="3">
                  <note><pitch><step>E</step><octave>4</octave></pitch><duration>4</duration></note>
                </measure>
              </part>
            </score-partwise>
        """.trimIndent()

        val measures = NotationLayoutEngine.layout(MusicXmlParser().parse(xml)).measures
        assertEquals(listOf(null, "2", "3"), measures.map { it.displayNumber })
    }

    @Test fun firstMeasureKeepsAnExplicitNonDefaultXmlNumber() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1">
                <measure number="5">
                  <attributes><divisions>1</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                  <note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note>
                </measure>
              </part>
            </score-partwise>
        """.trimIndent()

        val firstMeasure = NotationLayoutEngine.layout(MusicXmlParser().parse(xml)).measures.single()
        assertEquals("5", firstMeasure.displayNumber)
    }


    @Test fun dynamicsAtMeasureStartBelongToTheFollowingMeasure() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1">
                <measure number="1">
                  <attributes><divisions>1</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                  <note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note>
                </measure>
                <measure number="2">
                  <direction placement="below"><direction-type><dynamics><p/></dynamics></direction-type></direction>
                  <note><pitch><step>D</step><octave>4</octave></pitch><duration>4</duration></note>
                </measure>
              </part>
            </score-partwise>
        """.trimIndent()

        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        val dynamic = layout.dynamics.single()
        val secondMeasure = layout.measures.last()

        assertTrue(dynamic.x >= secondMeasure.left + secondMeasure.prefixWidth)
        assertFalse(layout.measures.first().eventOffsets.containsKey(
            ir.scorika.core.music.model.Rational.of(4)
        ))
        assertTrue(secondMeasure.eventOffsets.containsKey(
            ir.scorika.core.music.model.Rational.ZERO
        ))
    }


    @Test fun dynamicsClearTheActualStemExtentAndUseOsmdDefaultTextHeight() {
        fun dynamicBaseline(stem: String): Pair<Float, Float> {
            val xml = """
                <score-partwise>
                  <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
                  <part id="P1"><measure number="1">
                    <attributes><divisions>1</divisions></attributes>
                    <direction placement="below"><direction-type><dynamics><p/></dynamics></direction-type></direction>
                    <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><stem>$stem</stem></note>
                  </measure></part>
                </score-partwise>
            """.trimIndent()
            val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
            return layout.dynamics.single().let { it.y to it.fontSize }
        }

        val (upBaseline, upSize) = dynamicBaseline("up")
        val (downBaseline, downSize) = dynamicBaseline("down")

        assertEquals(23f, upSize, 0.001f)
        assertEquals(upSize, downSize, 0.001f)
        assertTrue("A downward stem must push the dynamic below its tip", downBaseline > upBaseline + 20f)
    }

    @Test fun dynamicsBelowUpperGrandStaffNeverOverlapLowerStaffLines() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Piano</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><staves>2</staves>
                  <clef number="1"><sign>G</sign><line>2</line></clef>
                  <clef number="2"><sign>F</sign><line>4</line></clef>
                </attributes>
                <direction placement="below">
                  <direction-type><dynamics><p/></dynamics></direction-type>
                  <staff>1</staff>
                </direction>
                <note><pitch><step>E</step><octave>4</octave></pitch>
                  <duration>1</duration><staff>1</staff></note>
                <backup><duration>1</duration></backup>
                <note><pitch><step>F</step><octave>3</octave></pitch>
                  <duration>1</duration><staff>2</staff></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()

        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        val dynamic = layout.dynamics.single()
        val lowerStaff = layout.staffs.first { it.staffNumber == 2 }
        val lowerStaffBottom = lowerStaff.top + 40f

        assertEquals(1, dynamic.staffNumber)
        // The label is moved completely below the lower staff, with the
        // normal label-height allowance, when the inter-staff gap is too small.
        assertTrue(dynamic.y - dynamic.fontSize * 0.85f >= lowerStaffBottom + 5f)
        assertTrue(dynamic.y > lowerStaffBottom)
    }

    @Test fun dynamicsIgnoreNotesOutsideTheirHorizontalCollisionSpan() {
        val xml = """
            <score-partwise>
              <part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions></attributes>
                <direction placement="below"><direction-type><dynamics><p/></dynamics></direction-type></direction>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><stem>up</stem></note>
                <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration><stem>down</stem></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        val dynamic = layout.dynamics.single()
        val staff = layout.staffs.single()
        assertTrue(dynamic.y < staff.top + 40f + 36f + dynamic.fontSize)
    }

    @Test fun dynamicsAndHairpinsUseMusicXmlPlacementAndGeometry() {
        val xml = """
            <score-partwise><part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
            <part id="P1"><measure number="1"><attributes><divisions>1</divisions></attributes>
              <direction><direction-type><dynamics placement="above" default-x="5" default-y="8"><pppp/></dynamics></direction-type></direction>
              <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration></note>
              <direction><direction-type><dynamics placement="below"><sfz/></dynamics></direction-type></direction>
              <note><pitch><step>D</step><octave>4</octave></pitch><duration>1</duration></note>
              <direction><direction-type><wedge type="crescendo" number="1" spread="0"/></direction-type></direction>
              <note><pitch><step>E</step><octave>4</octave></pitch><duration>1</duration></note>
              <direction><direction-type><wedge type="stop" number="1" spread="14"/></direction-type></direction>
            </measure></part></score-partwise>
        """.trimIndent()
        val layout = NotationLayoutEngine.layout(MusicXmlParser().parse(xml))
        val staff = layout.staffs.single()
        assertEquals(2, layout.dynamics.size)
        assertTrue(layout.dynamics.first().y < staff.top)
        assertTrue(layout.dynamics.last().y > staff.top + 40f)
        assertTrue(layout.dynamics.first().width > 0f && layout.dynamics.last().width > 0f)
        assertEquals(1, layout.dynamicWedges.size)
        assertTrue(layout.dynamicWedges.single().endX > layout.dynamicWedges.single().startX)
        assertEquals(14f, layout.dynamicWedges.single().endSpread)
    }

}
