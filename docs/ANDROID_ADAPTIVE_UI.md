# Android Adaptive UI

Scorika's Android UI adapts to the **available app window**, not just the physical device type or portrait/landscape orientation.

## Window size classes

The mobile app exposes three width classes:

| Width class | Available window width |
| --- | ---: |
| Compact | less than 600dp |
| Medium | 600dp to 839dp |
| Expanded | 840dp and wider |

Height classes are also available:

| Height class | Available window height |
| --- | ---: |
| Compact | less than 480dp |
| Medium | 480dp to 899dp |
| Expanded | 900dp and taller |

The measured Activity content root is the source of dimensions. Before its first layout pass, values fall back to the current Android Configuration. This supports rotation, split-screen, freeform/resizable windows and other changes to the available app area.

## Device type is not a layout decision

`DeviceType` is a best-effort hint:
- `HANDHELD`: normal Android UI mode with a smallest width below 600dp.
- `TABLET`: normal Android UI mode with a smallest width of at least 600dp.
- `TELEVISION`: Android television UI mode.
- `OTHER`: other UI modes.

A foldable or resized window can change its available size without changing its physical device identity. Therefore, most page layouts should branch on `widthSizeClass` / `heightSizeClass`, not on `deviceType`. The current See All handheld-landscape carousel is a documented, screen-specific exception: it uses the best-effort `HANDHELD` hint together with the measured landscape state. Do not generalize that exception to unrelated screens.

### How device type is resolved

The current resolver uses Android's configuration:
- `TELEVISION` when the UI mode is Android Television.
- For normal UI mode, `TABLET` when `smallestScreenWidthDp` is at least 600dp; otherwise `HANDHELD`.
- `OTHER` for other UI modes.

This is a form-factor hint, not a guarantee of physical hardware identity. In particular, a foldable, desktop/freeform window, or resized app can have a window size class that differs from the device-type hint. Use the measured window dimensions for responsive sizing.


## Access from an Activity or Fragment

`MainActivity` owns one `WindowInfoProvider` for its window and exposes its state as `windowInfo: StateFlow<WindowInfo>`.

Example from a Fragment:

```kotlin
val host = activity as? MainActivity ?: return
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        host.windowInfo.collect { info ->
            when (info.widthSizeClass) {
                WindowWidthSizeClass.COMPACT -> showCompactLayout()
                WindowWidthSizeClass.MEDIUM -> showMediumLayout()
                WindowWidthSizeClass.EXPANDED -> showExpandedLayout()
            }
        }
    }
}
```

For height-constrained controls, also inspect `info.heightSizeClass`. Keep the selected item, playback state, score position and other screen state in the ViewModel or existing state holders; only change the presentation when a size class changes.

## Activity chrome

The Activity uses a bottom navigation bar for Compact and Medium portrait windows. It uses the existing side navigation rail in landscape and for Expanded-width windows, including when a large tablet is held in portrait. The landscape rail is 64dp wide and remains on the left.

In landscape, the Activity uses the full app window. System bars are hidden and can be revealed temporarily with an edge swipe. The Menu action on the rail opens the shared navigation-menu sheet on the right, leaving the rail uncovered. That panel contains Home, Live, Search, and Settings destinations; selecting one follows the Activity's normal tab-navigation flow and closes the panel. See `ANDROID_GLOBAL_POLICY.md` for the detailed interaction contract.

## See All orientation-specific presentation

The current See All screen has three effective presentations: List, Grid, and Horizontal.

- Sections whose selected layout is Grid become a horizontally scrolling card carousel only when `deviceType == HANDHELD` and the measured app window is landscape.
- The carousel is not a new saved layout choice. The selected Grid state remains intact and returns to Grid when the handheld window returns to portrait.
- Handheld portrait and Tablet portrait/landscape keep the normal Grid. List remains vertical on every device and in every orientation.
- The carousel measures its card width from the available See All viewport, reveals part of the next card, and supports horizontal-scroll pagination.
- The See All Fragment observes `MainActivity.windowInfo` and rebinds its presentation when the window changes. Preserve the current item/scroll position and existing section state when adapting.

The exact default List section IDs and interaction invariants are maintained in `ANDROID_GLOBAL_POLICY.md`.

## Browse tabs in handheld landscape

The Browse screen has three category tabs (Songs, Books, Authors). When the measured window is both `HANDHELD` and landscape, these tabs move into the toolbar row immediately before its trailing actions and List/Grid display toggle. This removes the separate tab row and gives the result content more vertical space.

- Handheld portrait keeps the tabs in the full-width row below the toolbar.
- Tablet portrait and landscape keep the tabs below the toolbar.
- Search Results and taxonomy-result screens keep their existing tab placement; this rule applies only to Browse mode.
- Rotation and window resizing move the existing TabLayout between containers without resetting the selected category or its independent local search query.

## Ownership

- Window measurement and size classes belong to `app-mobile/adaptive`.
- Screen-specific layout decisions belong to each screen.
- MusicXML, playback, repositories and other domain behavior must not depend on window size classes.
- Do not use pixel resolution or a hard-coded phone/tablet check to select a page layout.
