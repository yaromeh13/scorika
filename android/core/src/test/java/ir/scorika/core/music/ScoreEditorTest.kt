package ir.scorika.core.music

import ir.scorika.core.music.editing.ChangePitch
import ir.scorika.core.music.editing.ScoreEditor
import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.NoteStep
import ir.scorika.core.music.model.Pitch
import ir.scorika.core.music.parser.MusicXmlParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ScoreEditorTest {
    @Test fun editUndoAndRedoKeepStableElementIdentity() {
        val xml = """
            <score-partwise><part-list><score-part id="P1"><part-name>Flute</part-name></score-part></part-list>
            <part id="P1"><measure number="1"><attributes><divisions>1</divisions></attributes>
            <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration><voice>1</voice></note>
            </measure></part></score-partwise>
        """.trimIndent()
        val editor = ScoreEditor(MusicXmlParser().parse(xml))
        val original = editor.score.parts.single().measures.single().elements.single() as Note
        editor.execute(ChangePitch(original.id, Pitch(NoteStep.G, 4)))
        val changed = editor.score.parts.single().measures.single().elements.single() as Note
        assertEquals(Pitch(NoteStep.G, 4), changed.pitch)
        assertEquals(original.id, changed.id)
        assertNotNull(editor.undo())
        val undone = editor.score.parts.single().measures.single().elements.single() as Note
        assertEquals(Pitch(NoteStep.C, 4), undone.pitch)
        assertNotNull(editor.redo())
        val redone = editor.score.parts.single().measures.single().elements.single() as Note
        assertEquals(Pitch(NoteStep.G, 4), redone.pitch)
    }
}
