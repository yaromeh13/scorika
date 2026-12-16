package ir.scorika.app.adaptive

import android.content.res.Configuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowInfoTest {

    @Test
    fun widthBreakpointsUseAvailableDpWidth() {
        assertEquals(WindowWidthSizeClass.COMPACT, info(widthDp = 599).widthSizeClass)
        assertEquals(WindowWidthSizeClass.MEDIUM, info(widthDp = 600).widthSizeClass)
        assertEquals(WindowWidthSizeClass.MEDIUM, info(widthDp = 839).widthSizeClass)
        assertEquals(WindowWidthSizeClass.EXPANDED, info(widthDp = 840).widthSizeClass)
    }

    @Test
    fun heightBreakpointsAreIndependentFromWidth() {
        assertEquals(WindowHeightSizeClass.COMPACT, info(widthDp = 400, heightDp = 479).heightSizeClass)
        assertEquals(WindowHeightSizeClass.MEDIUM, info(widthDp = 400, heightDp = 480).heightSizeClass)
        assertEquals(WindowHeightSizeClass.MEDIUM, info(widthDp = 400, heightDp = 899).heightSizeClass)
        assertEquals(WindowHeightSizeClass.EXPANDED, info(widthDp = 400, heightDp = 900).heightSizeClass)
    }

    @Test
    fun landscapeComesFromMeasuredWindowBounds() {
        assertTrue(info(widthDp = 900, heightDp = 600).isLandscape)
        assertFalse(info(widthDp = 600, heightDp = 900).isLandscape)
    }

    @Test
    fun deviceTypeIsOnlyAFormFactorHint() {
        val tablet = configuration().apply {
            smallestScreenWidthDp = 600
        }
        assertEquals(DeviceType.TABLET, info(800, 1000, tablet).deviceType)

        val television = configuration().apply {
            uiMode = Configuration.UI_MODE_TYPE_TELEVISION
        }
        assertEquals(DeviceType.TELEVISION, info(1280, 720, television).deviceType)
    }

    private fun info(
        widthDp: Int,
        heightDp: Int = 800,
        configuration: Configuration = configuration()
    ): WindowInfo = WindowInfo.fromBounds(
        widthPx = widthDp,
        heightPx = heightDp,
        density = 1f,
        configuration = configuration
    )

    private fun configuration() = Configuration().apply {
        orientation = Configuration.ORIENTATION_PORTRAIT
        uiMode = Configuration.UI_MODE_TYPE_NORMAL
        smallestScreenWidthDp = 360
    }
}
