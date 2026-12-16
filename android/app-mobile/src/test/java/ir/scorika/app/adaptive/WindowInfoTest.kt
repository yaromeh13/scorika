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
    fun orientationIsIndependentFromDeviceType() {
        assertTrue(info(widthDp = 900, heightDp = 600).isLandscape)
        assertFalse(info(widthDp = 600, heightDp = 900).isLandscape)
    }

    @Test
    fun deviceTypeIsOnlyAFormFactorHint() {
        assertEquals(
            DeviceType.TABLET,
            WindowInfo.resolveDeviceType(Configuration.UI_MODE_TYPE_NORMAL, 600)
        )
        assertEquals(
            DeviceType.HANDHELD,
            WindowInfo.resolveDeviceType(Configuration.UI_MODE_TYPE_NORMAL, 599)
        )
        assertEquals(
            DeviceType.TELEVISION,
            WindowInfo.resolveDeviceType(Configuration.UI_MODE_TYPE_TELEVISION, 1280)
        )
        assertEquals(
            DeviceType.OTHER,
            WindowInfo.resolveDeviceType(Configuration.UI_MODE_TYPE_DESK, 900)
        )
    }

    private fun info(
        widthDp: Int,
        heightDp: Int = 800,
        isLandscape: Boolean = widthDp > heightDp,
        deviceType: DeviceType = DeviceType.HANDHELD
    ): WindowInfo = WindowInfo.fromDimensions(
        widthDp = widthDp,
        heightDp = heightDp,
        isLandscape = isLandscape,
        deviceType = deviceType
    )
}
