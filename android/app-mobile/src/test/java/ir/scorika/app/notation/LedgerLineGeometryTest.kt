package ir.scorika.app.notation

import org.junit.Assert.assertEquals
import org.junit.Test

class LedgerLineGeometryTest {
    private val top = 100f
    private val spacing = 10f
    private val bottom = top + spacing * 4f

    @Test fun noteInSpaceImmediatelyAboveStaffDoesNotGetLedgerLineOnTopStaffLine() {
        assertEquals(emptyList<Float>(), LedgerLineGeometry.positions(top - 5f, top, spacing))
    }

    @Test fun firstLedgerLineAboveStaffStartsOneFullStaffSpaceOutside() {
        assertEquals(listOf(top - 10f), LedgerLineGeometry.positions(top - 10f, top, spacing))
        assertEquals(listOf(top - 10f), LedgerLineGeometry.positions(top - 15f, top, spacing))
    }

    @Test fun noteInSpaceImmediatelyBelowStaffDoesNotGetLedgerLineOnBottomStaffLine() {
        assertEquals(emptyList<Float>(), LedgerLineGeometry.positions(bottom + 5f, top, spacing))
    }

    @Test fun firstAndAdditionalLedgerLinesBelowStaffMatchVexFlowPositions() {
        assertEquals(listOf(bottom + 10f), LedgerLineGeometry.positions(bottom + 10f, top, spacing))
        assertEquals(listOf(bottom + 10f), LedgerLineGeometry.positions(bottom + 15f, top, spacing))
        assertEquals(
            listOf(bottom + 10f, bottom + 20f),
            LedgerLineGeometry.positions(bottom + 20f, top, spacing)
        )
    }

    @Test fun notesInsideStaffDoNotGetLedgerLines() {
        assertEquals(emptyList<Float>(), LedgerLineGeometry.positions(top + 20f, top, spacing))
    }
}
