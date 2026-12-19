package ir.scorika.app.notation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccidentalLayoutGeometryTest {
    @Test fun verticallyCollidingAccidentalsUseSeparateColumns() {
        val placements = AccidentalLayoutGeometry.layout(
            listOf(
                request("upper", 100f, 10f, 18f),
                request("lower", 105f, 14f, 18f),
            )
        )
        assertEquals(2, placements.values.map { it.column }.distinct().size)
        assertTrue(placements.getValue("lower").centerX < placements.getValue("upper").centerX)
    }

    @Test fun separatedAccidentalsShareOneColumn() {
        val placements = AccidentalLayoutGeometry.layout(
            listOf(
                request("upper", 90f, 10f, 18f),
                request("lower", 120f, 14f, 18f),
            )
        )
        assertEquals(1, placements.values.map { it.column }.distinct().size)
        assertEquals(2, placements.values.map { it.centerX }.distinct().size.let { 1 })
    }

    @Test fun widerGlyphMovesTheColumnFartherLeft() {
        val single = AccidentalLayoutGeometry.layout(
            listOf(request("single", 100f, 10f, 18f))
        ).getValue("single")
        val wide = AccidentalLayoutGeometry.layout(
            listOf(request("wide", 100f, 20f, 18f))
        ).getValue("wide")
        assertTrue(wide.centerX < single.centerX)
    }

    private fun request(id: String, y: Float, width: Float, height: Float) =
        AccidentalLayoutGeometry.Request(id, 100f, y, width, height, "staff-1-onset-1")
}
