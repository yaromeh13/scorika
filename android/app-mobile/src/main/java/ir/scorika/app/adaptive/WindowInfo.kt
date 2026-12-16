package ir.scorika.app.adaptive

import android.content.res.Configuration
import kotlin.math.roundToInt

/**
 * Width breakpoints are based on the available app-window width in dp,
 * not device resolution or orientation.
 */
enum class WindowWidthSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

/** Height classes are useful for layouts with vertically constrained content. */
enum class WindowHeightSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

/**
 * A best-effort form-factor hint. Layout decisions should use the window size
 * classes instead of this value because a device can be resized or folded.
 */
enum class DeviceType {
    HANDHELD,
    TABLET,
    TELEVISION,
    OTHER
}

/**
 * Current usable app-window dimensions and device hints.
 *
 * [widthDp] and [heightDp] are measured from the app root view when available.
 * Configuration values are used until the first layout pass.
 */
data class WindowInfo(
    val widthDp: Int,
    val heightDp: Int,
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass,
    val isLandscape: Boolean,
    val deviceType: DeviceType
) {
    val isCompactWidth: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.COMPACT

    val isMediumWidth: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.MEDIUM

    val isExpandedWidth: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.EXPANDED

    companion object {
        const val MEDIUM_WIDTH_MIN_DP = 600
        const val EXPANDED_WIDTH_MIN_DP = 840
        const val MEDIUM_HEIGHT_MIN_DP = 480
        const val EXPANDED_HEIGHT_MIN_DP = 900

        /**
         * Pure mapping function so breakpoints can be unit-tested without a device.
         * A zero measured dimension falls back to the matching Configuration value.
         */
        fun fromBounds(
            widthPx: Int,
            heightPx: Int,
            density: Float,
            configuration: Configuration
        ): WindowInfo {
            val safeDensity = density.takeIf { it > 0f } ?: 1f
            val widthDp = if (widthPx > 0) {
                (widthPx / safeDensity).roundToInt()
            } else {
                configuration.screenWidthDp.coerceAtLeast(0)
            }
            val heightDp = if (heightPx > 0) {
                (heightPx / safeDensity).roundToInt()
            } else {
                configuration.screenHeightDp.coerceAtLeast(0)
            }

            val widthClass = when {
                widthDp >= EXPANDED_WIDTH_MIN_DP -> WindowWidthSizeClass.EXPANDED
                widthDp >= MEDIUM_WIDTH_MIN_DP -> WindowWidthSizeClass.MEDIUM
                else -> WindowWidthSizeClass.COMPACT
            }
            val heightClass = when {
                heightDp >= EXPANDED_HEIGHT_MIN_DP -> WindowHeightSizeClass.EXPANDED
                heightDp >= MEDIUM_HEIGHT_MIN_DP -> WindowHeightSizeClass.MEDIUM
                else -> WindowHeightSizeClass.COMPACT
            }
            val landscape = if (widthDp > 0 && heightDp > 0) {
                widthDp > heightDp
            } else {
                configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            }

            val deviceType = when (configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) {
                Configuration.UI_MODE_TYPE_TELEVISION -> DeviceType.TELEVISION
                Configuration.UI_MODE_TYPE_NORMAL -> {
                    if (configuration.smallestScreenWidthDp >= MEDIUM_WIDTH_MIN_DP) {
                        DeviceType.TABLET
                    } else {
                        DeviceType.HANDHELD
                    }
                }
                else -> DeviceType.OTHER
            }

            return WindowInfo(
                widthDp = widthDp,
                heightDp = heightDp,
                widthSizeClass = widthClass,
                heightSizeClass = heightClass,
                isLandscape = landscape,
                deviceType = deviceType
            )
        }
    }
}
