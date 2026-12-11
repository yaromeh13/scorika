package ir.scorika.core.music

import ir.scorika.core.music.layout.NotationLayoutEngine
import ir.scorika.core.music.parser.MusicXmlParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
}
