package ir.scorika.app.ui.home

import ir.scorika.app.adaptive.DeviceType

enum class SeeAllLayout { LIST, GRID, HORIZONTAL }

/** Sections whose See All opens as a list; every other section opens as a grid. */
private val LIST_BY_DEFAULT = setOf(
    "home_song",
    "home_latest_songs",
    "home_history_songs",
    "home_favorite_songs",
    "home_latest_podcasts",
    "home_favorite_podcasts",
    "mobile_search_song",
    "mobile_search_podcast"
)

fun defaultSeeAllLayout(sectionId: String): SeeAllLayout =
    if (sectionId in LIST_BY_DEFAULT) SeeAllLayout.LIST else SeeAllLayout.GRID


/**
 * Resolve the visual presentation without changing the user's selected layout.
 * Only grid-based See All pages on handheld landscape windows become carousels.
 */
fun resolveSeeAllPresentationLayout(
    selected: SeeAllLayout,
    deviceType: DeviceType,
    isLandscape: Boolean
): SeeAllLayout = if (
    selected == SeeAllLayout.GRID &&
    deviceType == DeviceType.HANDHELD &&
    isLandscape
) {
    SeeAllLayout.HORIZONTAL
} else {
    selected
}
