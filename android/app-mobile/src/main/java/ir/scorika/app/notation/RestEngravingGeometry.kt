package ir.scorika.app.notation

/**
 * Geometry for rest glyphs. Default vertical placement follows conventional
 * staff positions used by the bundled OSMD reference: whole rests hang from
 * the fourth line; half and shorter rests are centered on the middle line.
 */
internal object RestEngravingGeometry {
    const val VEXFLOW_MUSIC_GLYPH_SIZE = 40f

    /** The Web App NoteType() wrapper supports these five values and defaults every other value to quarter. */
    fun vexFlowDurationType(durationType: String): String = when (durationType) {
        "whole", "half", "quarter", "eighth", "16th" -> durationType
        else -> "quarter"
    }

    /** Zero-based staff line from the top (five-line staff). */
    fun staffLine(durationType: String): Int =
        if (durationType == "whole") 3 else 2

    fun baselineY(staffTop: Float, staffLineSpacing: Float, durationType: String): Float =
        staffTop + staffLine(durationType) * staffLineSpacing

    /** VexFlow getModifierStartXY() rest offsets, in staff spaces. */
    fun dotShiftInStaffSpaces(durationType: String): Float = when (durationType) {
        "whole" -> 0.5f
        "half", "quarter", "eighth", "16th" -> -0.5f
        "32nd", "64th" -> -1.5f
        "128th", "256th" -> -2.5f
        "512th" -> -3.5f
        "1024th" -> -4.5f
        else -> -0.5f
    }

    fun dotBaselineY(baselineY: Float, staffLineSpacing: Float, durationType: String): Float =
        baselineY + dotShiftInStaffSpaces(durationType) * staffLineSpacing
}
