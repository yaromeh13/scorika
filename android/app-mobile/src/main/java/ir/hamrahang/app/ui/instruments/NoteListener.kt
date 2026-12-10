package ir.hamrahang.app.ui.instruments

/** UI callback from instrument widgets (e.g. CPiano). */
interface NoteListener {
    fun onNoteOn(midiNote: Int, velocity: Float = 1f)
    fun onNoteOff(midiNote: Int)
}
