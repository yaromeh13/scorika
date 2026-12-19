package ir.scorika.app.notation

import org.junit.Assert.assertEquals
import org.junit.Test

class RestEngravingGeometryTest {
    private val staffTop = 100f
    private val spacing = 10f

    @Test fun webDurationMappingMatchesTheVexFlowWrapperFallback() {
        listOf("breve", "long", "32nd", "64th", "128th").forEach { type ->
            assertEquals("quarter", RestEngravingGeometry.vexFlowDurationType(type))
        }
        assertEquals("whole", RestEngravingGeometry.vexFlowDurationType("whole"))
        assertEquals("half", RestEngravingGeometry.vexFlowDurationType("half"))
        assertEquals("eighth", RestEngravingGeometry.vexFlowDurationType("eighth"))
        assertEquals("16th", RestEngravingGeometry.vexFlowDurationType("16th"))
    }

    @Test fun wholeRestHangsFromFourthStaffLine() {
        assertEquals(130f, RestEngravingGeometry.baselineY(staffTop, spacing, "whole"), 0.001f)
        assertEquals(3, RestEngravingGeometry.staffLine("whole"))
    }

    @Test fun halfRestSitsOnMiddleStaffLine() {
        assertEquals(120f, RestEngravingGeometry.baselineY(staffTop, spacing, "half"), 0.001f)
        assertEquals(2, RestEngravingGeometry.staffLine("half"))
    }

    @Test fun shorterRestsAreCenteredOnMiddleStaffLine() {
        listOf("quarter", "eighth", "16th", "32nd", "64th", "128th").forEach { type ->
            assertEquals(120f, RestEngravingGeometry.baselineY(staffTop, spacing, type), 0.001f)
        }
    }

    @Test fun wholeRestDotIsAboveItsBaselineByHalfStaffSpace() {
        assertEquals(135f, RestEngravingGeometry.dotBaselineY(130f, spacing, "whole"), 0.001f)
    }

    @Test fun halfAndQuarterRestDotsAreBelowTheirBaselineByHalfStaffSpace() {
        assertEquals(115f, RestEngravingGeometry.dotBaselineY(120f, spacing, "half"), 0.001f)
        assertEquals(115f, RestEngravingGeometry.dotBaselineY(120f, spacing, "quarter"), 0.001f)
    }

    @Test fun shorterRestDotOffsetsFollowVexFlow() {
        assertEquals(105f, RestEngravingGeometry.dotBaselineY(120f, spacing, "32nd"), 0.001f)
        assertEquals(95f, RestEngravingGeometry.dotBaselineY(120f, spacing, "128th"), 0.001f)
    }

    @Test fun musicGlyphSizeMatchesVexFlowThirtyPointDefault() {
        assertEquals(40f, RestEngravingGeometry.VEXFLOW_MUSIC_GLYPH_SIZE, 0.001f)
    }
}
