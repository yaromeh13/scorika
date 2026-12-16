package ir.scorika.app.ui.home

import ir.scorika.app.adaptive.DeviceType
import org.junit.Assert.assertEquals
import org.junit.Test

class SeeAllLayoutTest {

    @Test
    fun handheldLandscapeGridUsesHorizontalCarousel() {
        assertEquals(
            SeeAllLayout.HORIZONTAL,
            resolveSeeAllPresentationLayout(
                SeeAllLayout.GRID,
                DeviceType.HANDHELD,
                isLandscape = true
            )
        )
    }

    @Test
    fun handheldPortraitKeepsGrid() {
        assertEquals(
            SeeAllLayout.GRID,
            resolveSeeAllPresentationLayout(
                SeeAllLayout.GRID,
                DeviceType.HANDHELD,
                isLandscape = false
            )
        )
    }

    @Test
    fun tabletLandscapeKeepsGrid() {
        assertEquals(
            SeeAllLayout.GRID,
            resolveSeeAllPresentationLayout(
                SeeAllLayout.GRID,
                DeviceType.TABLET,
                isLandscape = true
            )
        )
    }

    @Test
    fun explicitlySelectedListIsNeverChanged() {
        assertEquals(
            SeeAllLayout.LIST,
            resolveSeeAllPresentationLayout(
                SeeAllLayout.LIST,
                DeviceType.HANDHELD,
                isLandscape = true
            )
        )
    }
}
