package ir.scorika.core.music

import ir.scorika.core.music.midi.Midi2NoteEncoder
import org.junit.Assert.assertEquals
import org.junit.Test

class UmpEncoderTest {
    @Test fun encodesTwoWordMidi2NoteOn() {
        val packet = Midi2NoteEncoder.noteOn(0, 0, 60, 0x8000)
        assertEquals(2, packet.words.size)
        assertEquals(0x4, packet.messageType)
        assertEquals(0x40903C00, packet.words[0])
        assertEquals(0x80000000.toInt(), packet.words[1])
    }
    @Test fun zeroVelocityIsStillMidi2NoteOn() {
        val packet = Midi2NoteEncoder.noteOn(0, 0, 60, 0)
        assertEquals(0x9, (packet.words[0] ushr 20) and 0x0F)
    }
}
