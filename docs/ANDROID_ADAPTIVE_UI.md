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

A foldable or resized window can change its available size without changing its physical device identity. Therefore, page layouts must branch on `widthSizeClass` / `heightSizeClass`, not `deviceType`.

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

The Activity uses a bottom navigation bar for Compact and Medium windows. Expanded windows use the existing side navigation rail, including when a large tablet is held in portrait. Actual system-bar visibility remains tied to orientation, not device type.

## Ownership

- Window measurement and size classes belong to `app-mobile/adaptive`.
- Screen-specific layout decisions belong to each screen.
- MusicXML, playback, repositories and other domain behavior must not depend on window size classes.
- Do not use pixel resolution or a hard-coded phone/tablet check to select a page layout.
