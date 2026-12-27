# Scorika Android Mobile — Global Behavior & Development Policy

> **Document status:** Evolving, canonical policy for the Scorika Android mobile application.  
> **Scope:** `:app-mobile` and its use of the shared `:core` module.  
> **Evidence rule:** This document separates verified repository implementation from approved product direction and work that is still incomplete. A class or capability present in source is not proof that every edge case is complete or tested.

## 1. Purpose and document rules

Scorika is a music-score, playback, learning, and practice application. Android is a native application, not a Web App wrapper.

This policy governs Android mobile behavior and development. It does not redefine the independent Web App or its browser-specific behavior.

- Treat explicit product decisions in this policy as normative.
- Before changing behavior, reopen the current Kotlin, XML, Gradle, and server files named in the relevant section. Do not rely only on an old patch, chat excerpt, or this document.
- Keep verified implementation notes separate from intended behavior and incomplete work.
- Prefer small, architecture-aligned changes. Preserve existing screens, navigation, user data, score/editor state, and playback unless the requested behavior requires a change.
- Do not invent API routes, query parameters, JSON fields, database columns, or authentication behavior.
- Do not change Gradle, AGP, Kotlin, KSP, JDK, SDK levels, or dependency versions without explicit approval.
- Never commit API keys, access tokens, passwords, database credentials, signing credentials, or other secrets. Server configuration and credentials remain outside Android source and public documentation.
- Update this policy when an approved Android behavior, module boundary, or shared API contract changes.

## 2. Policy selection and precedence

- For Android mobile work in `android/app-mobile/`, use this document: `docs/ANDROID_GLOBAL_POLICY.md`.
- For shared score, parser, notation, playback-planning, or repository-contract work in `android/core/`, read this policy and `docs/ANDROID_MUSIC_CORE.md`. This policy governs how the mobile app consumes Core; the Music Core document records the current implementation, integration behavior, validation status, and known limitations.
- The Web App has its own policy: `docs/WEB_APP_POLICY.md`. A shared API change must be reconciled with that policy and with the current PHP implementation.
- Catalog and media artwork has one cross-platform source of truth: `docs/IMAGE_POLICY.md`. Android and Web App must use the same metadata-source priorities defined there; only platform-specific loading/rendering mechanics may differ.
- These documents are complementary. The Android policy does not override Web App behavior, and the Web App policy does not prescribe Android UI or rendering.
- If a change spans Android and the Web App/API, inspect both clients and the server contract before editing. Update the relevant policies in the same change.

## 3. Android project and technical baseline

### 3.1 Project layout

Open `android/` in Android Studio.

| Module | Current role |
|---|---|
| `:app-mobile` — `android/app-mobile/` | Android application: mobile screens, application integration, Android-specific UI, and app-level audio integration. |
| `:core` — `android/core/` | Shared music/domain infrastructure and reusable score functionality. It is an Android library module and must not depend on the application module. |

The Gradle settings currently include only `:core` and `:app-mobile`. Do not reintroduce an Android TV module or TV-only navigation architecture unless the product owner explicitly approves a separate platform.

### 3.2 Current application identity and SDK settings

The current values verified in `android/app-mobile/build.gradle.kts`, `android/core/build.gradle.kts`, and `android/settings.gradle.kts` are:

| Property | Current value |
|---|---|
| Mobile module | `:app-mobile` |
| Mobile namespace | `ir.scorika.app` |
| Mobile application ID | `ir.scorika.app` |
| Mobile min SDK | 24 |
| Mobile compile SDK | 36 |
| Mobile target SDK | 36 |
| Core namespace | `ir.scorika.core` |
| Core min SDK | 21 |
| Core compile SDK | 34 |
| Java/Kotlin JVM target | 17 |
| View binding | Enabled in the mobile module |

The version catalog and wrapper are authoritative. At the current repository baseline, the wrapper is Gradle 8.14.4; the version catalog declares AGP 8.13.2, Kotlin 2.4.20, and KSP 2.3.15. Always re-read these files before changing or documenting versions:

- `android/gradle/wrapper/gradle-wrapper.properties`
- `android/gradle/libs.versions.toml`
- `android/app-mobile/build.gradle.kts`
- `android/core/build.gradle.kts`

Do not copy Hamrahang's SDK levels, package IDs, dependency versions, or module assumptions into Scorika.

### 3.3 Module dependency rules

The current dependency direction is:

```text
:app-mobile  ──────>  :core
```

- Core must not depend on `:app-mobile`, its Activities, Fragments, Android Views, app-owned resources, or presentation classes.
- Put reusable score/domain models, parsing, notation layout, editing commands, and shared music logic in Core when they are genuinely platform-independent or reusable.
- Keep Activity/Fragment lifecycle, navigation, Android screen composition, permissions, Android service integration, and app-specific presentation in `:app-mobile`.
- Do not duplicate Core repositories, parsers, score models, or playback-planning logic inside the app module.
- Core must expose domain-oriented contracts; it must not return app-specific View or screen models.
- Do not move app resources into Core merely to avoid a small amount of duplication. Resource ownership must follow actual shared use.
 
### 3.4 Core type naming, shared contracts, and title resolution

Use the following naming and ownership rules for Kotlin code shared through `:core`:

- Keep API/transport models in the `data` layer and name them with the `Dto` suffix (for example, `SongDto`). Keep catalog/domain models in the `domain` layer with the entity name (for example, `Song`, `Book`, and `Author`). Keep conversion at an explicit mapper boundary; do not make a DTO double as the domain model.
- The catalog has exactly three canonical domain item types: `Song`, `Book`, and `Author`. Each fully qualified class must have one canonical declaration. Do not add a second `Song`, `Book`, or `Author` declaration under a data folder or another source file with the same package and class name.
- Keep source directories, package declarations, and type ownership aligned when adding or moving files. A file's physical folder does not change its Kotlin package. The current `LocalizedTitle.kt` and `songMapper.kt` have historical folder/package mismatches; preserve their existing package/API when making unrelated changes, and treat any path cleanup as a deliberate, separately verified refactor.
- Put reusable domain contracts and shared algorithms in Core. Do not duplicate their logic in Fragments, adapters, ViewModels, or individual screens. Keep UI-only fallback/presentation decisions in `:app-mobile`.
- A shared top-level Kotlin function (such as `resolveLocalizedTitle`) is a package-level API, not a mutable global variable or singleton. It must not own or mutate global state; when a default argument reads shared configuration (as the title resolver does with `AppState.language`), document that dependency and allow callers/tests to pass the value explicitly for deterministic behavior. Avoid creating a second resolver with slightly different fallback rules.
- Do not rename established Kotlin packages merely to match the Android Gradle namespace. Namespace, Kotlin package, and source-folder layout are related but distinct; package migrations require checking all imports and consumers.

#### Canonical localized-title contract

The current Core implementation is `LocalizedTitle.kt` (package `ir.scorika.tv.domain`):

- `LocalizedTitle` exposes the canonical `names: Map<String, String>?` contract and a computed `title` getter. The getter delegates to the shared top-level `resolveLocalizedTitle(names)` function.
- The default language input is `AppState.language`; callers may pass an explicit language to `resolveLocalizedTitle(names, language)`. This uses the app's selected language value, not an independently inferred device locale.
- Resolution order is: exact selected language tag, its base language, English (`en`), then the first non-blank value in the `names` map.

- Author cards use the separate Core function `resolveAuthorCardTitle(names, language)`; do not change the general catalog-title resolver for this presentation rule. When the selected app language is English, an Author card shows only its English name. For a non-English language, it shows the selected-language name first and the English name beneath it when both exist. If the selected-language name is missing, it shows only English. It never uses an unrelated language as an Author-card fallback; the UI may use the stable item ID when no English name exists.
- Apply this Core presentation in every Author-card data path (Home, favorites, Browse, and Search). Grid and horizontal card layouts, as well as compact list rows, must render the same primary/secondary pair. Other catalog item types continue using the existing title and subtitle behavior.
- Language tags are trimmed, lowercased, and normalized so underscore and hyphen separators are equivalent (for example, `fa_IR` and `fa-ir`).
- Empty or missing `names`, or a map with no non-blank values, resolves to an empty string. The resolver does **not** fall back to the legacy singular `name` field.
- Keep legacy `name` properties only where required for API/persistence compatibility; do not use them to override `names` or create a competing title-resolution path.
- When a screen requires a non-empty label, apply an explicit presentation fallback at the UI boundary (normally the item's stable `id`). Do not hide that fallback inside the shared resolver.
- Catalog domain models that display localized titles should implement `LocalizedTitle`. Cards, lists, search results, and detail headers must use the shared `title`/resolver contract rather than implementing their own language selection.
- The current `LocalizedTitleTest.kt` covers selected-language match, English fallback, normalized language keys, first non-blank fallback, and empty/missing maps. Add an explicit base-language fallback test as part of the next resolver-test update; the implementation already supports that fallback.



## 4. Native Android product architecture

### 4.1 Native application boundary

- Android must remain primarily native. Do not replace the application with a full-screen WebView or embed the complete Web App as the Android implementation.
- Android score display is based on the native notation-layout/Canvas path. Keep the Web App's VexFlow renderer independent; do not make Android depend on the browser renderer.
- A limited WebView may be considered only for a separately approved, isolated purpose. It must not become the main application shell or the owner of score state, navigation, or playback.
- Preserve the existing Android app shell and its current navigation when adding score-workspace functionality. A new score feature must integrate into the app rather than replacing unrelated screens.

### 4.2 Web App independence

The Web App remains an independent browser application. Its responsive layout and orientation-dependent presentation must continue to work as implemented.

- Do not force a fixed orientation in Android as a way to imitate one Web App layout.
- Do not port Web App CSS breakpoints or browser navigation into Android.
- The Web App's clickable SVG on-screen instrument/piano remains a Web App interaction. Android retains its own native circular `CPiano` widget and native touch interaction.
- A change to Android notation or piano interaction must not silently alter the Web App's SVG behavior.
- Shared behavior belongs in a documented data/domain contract, not in a dependency from one platform's UI implementation to the other.

### 4.3 Score workspace and notation

The Android music-core implementation is recorded in `docs/ANDROID_MUSIC_CORE.md`. It includes a platform-independent score model, a secure MusicXML/MXL importer, a duration- and density-aware linear notation layout, and a native Canvas renderer. Engraving remains incremental and must be validated independently from parsing and playback.

Policy:

- MusicXML is the source format for imported score structure. Preserve source information when a construct is not yet understood or rendered.
- Keep parsing, notation layout, rendering, and playback support as separately verifiable capabilities. Parsing a construct does not prove that it is engraved or played correctly.
- Do not silently convert unsupported notation into a different musical meaning.
- Keep the native renderer reusable and independent from Activity/Fragment code.
- Canvas rendering is an incremental native engraving engine, not a complete engraving engine. Do not describe it as feature-equivalent to VexFlow or as supporting every MusicXML construct.
- Android score presentation intentionally remains one continuous horizontal score. All measures follow one another on the same staff rows and are navigated with horizontal scrolling. Do not add automatic page/system wrapping or copy OSMD's reflow behavior unless the product requirement changes.
- Measure width must account for rhythmic duration and event density. Reserve readable space for clefs, key/time signatures, accidentals, noteheads, ledger lines, stems, beams, and barlines; avoid placing the first note underneath a barline or signature.
- Render distinct MusicXML barline styles and repeat marks as distinct visual forms. Preserve clef changes at their actual musical positions and calculate note staff positions from the active clef, including its line.
- Current native rendering includes staff/measure layout, clefs, key/time signatures, common barline styles/repeat dots, note/rest duration shapes, accidentals, ledger lines, stems, dots, and basic beam groups. Unsupported constructs must remain visibly or diagnostically unsupported rather than being silently reinterpreted.
- The score/track-bar switch and track-bar measure blocks remain a separate presentation of the existing playback plan. Engraving/layout changes must not change playback routing, measure order, mute/solo, instrument selection, or transport policy.
- OSMD files under `o/` may be consulted as a behavioral/reference implementation when a MusicXML or engraving detail is unclear. Do not make Android depend on its JavaScript bundle, WebView, or browser rendering pipeline.
- Expand engraving incrementally with tests and explicit support boundaries. Chords, ties, dynamics, articulations, ornaments, lyrics, tuplets, and more complex beam/tie groups still require deliberate implementation and validation.
- Follow `docs/ANDROID_SCORE_ENGRAVING.md` for the native Canvas coordinate system, staff spacing, VexFlow 5.11.0 comparison baseline, clef size/baseline anchoring, Bravura/SMuFL glyph handling, and the required engraving validation checklist. Treat that document as the detailed reference; keep this policy as the architectural and product-level rule set.
- Per-note or per-element interaction must be attached to stable score/layout identities, not inferred from transient pixel positions alone.
- Keep score editing command-based where the existing Core design provides commands, composite commands, undo/redo, and revision tracking. New edits must preserve undoability and deterministic state transitions.

### 4.4 MusicXML and MXL import boundaries

The importer supports MusicXML `score-partwise` and compressed MXL. It does not yet support `score-timewise`. The parser also preserves beam/stem/notehead, articulation/ornament, measure barline/repeat/ending, metronome-tempo, and dynamic-mark metadata for rendering and later editing work.

- Keep external entities and external DTD loading disabled.
- Do not extract MXL archive paths directly to the filesystem. Preserve the current in-memory archive handling unless a reviewed requirement changes it.
- Retain the original XML alongside the parsed model where the current model supports it.
- Grace notes, unpitched notes, and other unsupported notation must remain explicitly unsupported/incomplete; never reinterpret them as ordinary pitched notes.
- Repeats are currently retained as navigation metadata. Do not invent repeat counts or playback traversal until implemented and specified.
- Missing MusicXML velocity remains missing in the parsed model; the audio backend must apply a documented default rather than altering the source model.

## 5. Audio and playback policy

### 5.1 Audio ownership and backend

The Android mobile module currently declares the FluidSynth KMP dependency in `android/app-mobile/build.gradle.kts`. FluidSynth is the active native synthesis backend used by CPiano and the instrument-selection UI. SoundFont files are loaded by `SoundFontManager` through `SoundFontStore`; the bundled Fluid R3 banks are packaged as Android assets after the build preparation task. MIDI 2.0 UMP encoding is still not wired directly to FluidSynth; score playback must use an explicit adapter to FluidSynth's supported event API.

- Keep Android audio native; do not route Android score playback through the Web Audio API or a WebView.
- Keep the score model and playback plan independent from the concrete audio backend.
- Keep the score-playback adapter explicit between the platform-neutral playback representation and FluidSynth's supported MIDI/event API. Do not pass MIDI 2.0 UMP packets directly to FluidSynth.
- Document capability gaps and any conversion/loss behavior in the adapter.
- A backend failure or missing instrument must be detectable. Do not report a sample or instrument as ready when loading failed.
- Do not block score display or leave the whole application indefinitely waiting for an instrument/sample load.

### 5.2 Musical timing and track behavior

- Musical event positions must derive from score timing and the transport/sequencer clock, not from UI frame rate or timer callback counts.
- Preserve deterministic ordering for events at the same musical position.
- Keep parts/playback tracks independently addressable where the score structure requires it.
- Per-track instrument override is separate from the source instrument metadata. A user override takes precedence for its own playback track only; it must not rewrite the imported MusicXML source.
- Mute and Solo must affect only the intended playback tracks. Reset transient track state when a different score is loaded unless the product explicitly defines persistence.
- Selecting a measure is navigation/playback intent; do not alter the underlying score merely because the user changes the playback start position.
- The MusicXML player's Track Bar is a separate presentation of the expanded playback timeline. Its measure blocks seek to the matching playable-bar start, and track mute/solo/instrument controls remain attached to their playback tracks.
- Number the Track Bar blocks sequentially at five-block intervals: leave block 1 unnumbered, then show 5, 10, 15, 20, and so on. The sequence follows the ordered playable-bar timeline, including repeated occurrences.
- The **Measure numbers in track bar** option appears immediately after **Show measure lines** in the instrument/options sheet. It is persisted in `SynthAudioPreferences`, defaults to enabled, and hides only the numeric labels when disabled. Do not disable block highlighting, seeking, or scrolling with this option.
- The Track Bar's horizontal timeline follows the active playback measure when it changes, scrolling only when needed to keep the active block visible. Its fixed track-information column does not scroll. This is measure-based following, not exact pixel synchronization with the score Canvas.
- Preserve the current playback state when unrelated UI refreshes or screen transitions occur.

### 5.3 MusicXML player Sustain control

- The Sustain shortcut belongs to the currently open `MusicXmlPlayerFragment` score session. It is not a global synthesizer preference and must not persist when a different score is opened.
- In landscape, place the Sustain button in the vertical navigation rail immediately before the FluidSynth settings button. Keep it hidden in portrait; do not move it to the top app bar.
- The button is a toggle. Its default/reset state is OFF and visually dimmed (45% alpha); ON is shown at full opacity. Keep the existing `ic_sustain` artwork.
- Enabling/disabling Sustain sends the standard MIDI Control Change message CC64 (value 127 when enabled, 0 when disabled) through the FluidSynth adapter. It is independent of Reverb and Chorus.
- The setting applies to the FluidSynth channels used by the currently playing score. It must not be stored as an app-wide audio preference or carried into another score.
- Reset the toggle and release the pedal when a new score session is created or the player is destroyed. Do not leave sustained notes sounding after leaving the score.
- Pause and Seek must silence currently held/sustained notes while preserving the user's selected Sustain ON/OFF state for continued playback.
- If the backend cannot apply the CC64 command, do not change the UI state to ON; retain the previous state.
- Validate the toggle's visual state, audible sustain/release behavior, score replacement reset, player exit cleanup, and Pause/Seek behavior on a device or emulator. Record test success only when it has actually been run.

### 5.4 Portrait Home brand mark

- On the portrait Home screen, render the existing Core drawable `hamrah_music` centered above the native `CPianoView` as the first item in the Home vertical list.
- Keep the mark decorative and non-clickable. It scrolls with the existing Home content; do not make it a fixed overlay.
- This brand mark is portrait-only. Preserve the current landscape Home arrangement with the piano and Library shortcuts side by side.
- Do not modify the drawable artwork or replace the native piano widget.

### 5.5 Portrait Home piano sizing
- On portrait Home, size the native `CPianoView` from the measured Home `RecyclerView` viewport rather than a fixed dp height.
- The piano view is centered horizontally and uses 96% of the available content width, leaving equal side margins.
- Its item occupies the remaining visible viewport height after accounting for the Home brand mark and the 72dp quick instrument strip. Home shortcuts and content sections remain after the piano in the same scrollable list.
- Recalculate the dimensions when the Home viewport changes, including configuration and window-size changes. Do not use device-screen metrics as a substitute for the measured Home container.
- Keep the dedicated CPiano screen and the separate landscape Home piano/shortcuts arrangement unchanged.

### 5.6 Existing piano widget

The existing circular `CPiano` widget is part of the Android app shell.

- Keep it native and preserve its existing touch interaction while integrating new score functionality.
- Do not replace it with a WebView, VexFlow output, or a screenshot of the Web App piano.
- Shared note naming or pitch conversion must live in an appropriate music/domain layer, not in duplicated UI-specific conversion tables.


### 5.7 CPiano behavior, controls, and screen placement

`CPiano` is the native circular 12-note keyboard used by the Android app. Its reusable rendering and touch handling live in Core; its octave control, preference storage, screen host, and Home placement live in the mobile app.

#### Implementation ownership

| Responsibility | Current implementation |
|---|---|
| Native piano drawing and touch handling | `android/core/src/main/java/ir/scorika/core/instruments/CPianoView.kt` |
| Note event callback contract | `NoteListener` in Core |
| Shared octave preference and reusable slider | `android/app-mobile/src/main/java/ir/scorika/app/ui/instruments/CPianoOctaveControlView.kt` |
| Dedicated full-screen instrument screen | `android/app-mobile/src/main/java/ir/scorika/app/ui/instruments/CPianoFragment.kt` |
| Home portrait/landscape placement | `android/app-mobile/src/main/java/ir/scorika/app/ui/home/HomeFragment.kt` and `android/app-mobile/src/main/res/layout/fragment_home.xml` |
| Retained SVG asset | `android/app-mobile/src/main/assets/scorika/instruments/cpiano/cpiano.svg` |

The Android `CPianoView` currently draws its own vector paths and labels on a native Canvas. It does not load the bundled `cpiano.svg` at runtime. The SVG asset must not be described as the active Android renderer or used as a reason to replace the native View with WebView/SVG rendering. The browser's clickable SVG piano remains an independent Web App implementation.

#### Piano notes and touch behavior

- The widget presents 12 chromatic pitch classes in this order: C, C♯/D♭, D, D♯/E♭, E, F, F♯/G♭, G, G♯/A♭, A, A♯/B♭, B.
- The selected octave determines the MIDI base. Core currently calculates C as `12 * (octave + 1)`, then adds the selected pitch-class index (0–11).
- The octave is constrained to 1–8. The initial/default octave is 4.
- The center tuner indicator and the visible `OCT n` label are part of the native drawing.
- Touch is handled by `CPianoView`, not by an overlay or WebView. The View supports multiple simultaneous pointers, moving a held pointer between note sectors, and releasing notes on pointer-up, cancellation, or detachment.
- A note is sent through `NoteListener.onNoteOn(midiNote, velocity)` when it becomes active and `onNoteOff(midiNote)` when its final active pointer is released. Do not duplicate touch hit-testing in Fragment or Activity code.
- Changing octave releases notes currently held by this View before changing its MIDI base. Preserve this behavior to avoid leaving a note sounding at the old pitch.
- The current Home and dedicated CPiano screen listeners route note events to `AudioEngineHolder.engine` on channel 0. Keep the widget itself independent from FluidSynth or any concrete audio engine; audio routing belongs to its host.

#### Octave control and persistence

- The octave slider is CPiano-specific, not a generic instrument setting. Do not automatically apply it to other instruments or score tracks.
- Its supported range is 1 through 8, with endpoint labels `1` and `8`; the default is `4`.
- The slider maps SeekBar progress 0–7 to octave 1–8. Clamp values at the preference and View boundaries.
- The selected octave is shared by Home and the dedicated CPiano screen and is persisted in the app's private SharedPreferences file `cpiano_preferences`, key `selected_octave`.
- Use `CPianoOctavePreferences.get/set` and `CPianoOctaveControlView` rather than adding another preference key, another slider implementation, or screen-local persistence.
- A user slider change updates the visible CPiano instance(s) and the shared preference. Programmatic synchronization of the slider must not be treated as a new user change.

#### Placement on Home

Home uses two different layouts depending on the device orientation. Keep this responsive behavior; do not lock the Activity orientation or force one arrangement into the other.

1. **Portrait Home**
   - The vertical Home `RecyclerView` order is: brand mark, native CPiano, quick instrument strip, octave slider, Library shortcuts, then Home content sections.
   - The quick instrument strip is immediately after the piano; the octave slider follows the strip.
   - The piano width is 96% of the measured content width, centered with equal side margins. Its height is calculated from the measured Home viewport after accounting for the brand item, 72dp quick instrument strip, and 56dp octave-control row.
   - The piano and slider scroll with the Home list; neither is a fixed overlay.
2. **Landscape Home**
   - Home switches to the dedicated horizontal layout: the piano occupies the left 64% area and the Library panel occupies the right 36% area.
   - Inside the right Library panel, the vertically scrolling Library shortcuts appear first and occupy the flexible height; the 56dp octave slider is placed directly below them at the bottom of the panel.
   - The vertical Home sections list is hidden in this layout. Do not move the octave slider below the shortcuts or place it over the piano.

#### Dedicated CPiano instrument screen

- `CPianoFragment` hosts the same reusable native `CPianoView` in a full-screen vertical layout.
- The order is toolbar, flexible piano area, then the octave slider at the bottom. The piano receives the remaining height between the toolbar and slider.
- In portrait, the toolbar provides Back, the localized CPiano title, and the instrument-selection action.
- The instrument-selection action opens the existing shared instrument options sheet through `MoreSheetDialogFragment.showInstrumentOptions(...)`. Do not create a second instrument picker for CPiano.
- In landscape, the Back and instrument-selection toolbar buttons are hidden by the current orientation handling. Preserve the existing host/navigation behavior rather than adding a new landscape toolbar without approval.
- The quick instrument strip sits between the piano and octave slider. The selected GM program is initialized from `InstrumentProgramState.channelZeroProgram`; the Fragment also saves its current program in instance state.
- The selected octave is restored from the shared preference when the screen is recreated; the Fragment also saves the current octave in its instance state.

#### Change-safety and validation

Before changing CPiano, inspect the current Core View, the shared octave control, the dedicated Fragment, Home composition, and `fragment_home.xml`. Keep the following invariants:
- Home and the dedicated CPiano screen use the same octave preference and slider implementation.
- Portrait and landscape placements remain distinct and in the documented order.
- The piano remains a native Core View, with note events exposed through `NoteListener`; do not move app-specific audio routing into Core.
- Do not change the 12-note ordering, MIDI octave calculation, multi-touch release behavior, or octave range as an incidental UI refactor.
- Do not confuse the CPiano octave with score transposition, score-part instrument selection, or a global synthesizer setting.
- Validate portrait and landscape Home, the dedicated instrument screen, octave persistence across navigation/recreation, simultaneous touch/release behavior, and note audio routing. Run the mobile assemble task for Android UI changes; do not claim device validation unless it was actually performed.


### 5.8 Shared quick instrument access

The five-item quick instrument strip is a reusable Core View, hosted by Home and the dedicated CPiano screen.

#### Ownership and placement

- Shared implementation: `android/core/src/main/java/ir/scorika/core/instruments/InstrumentQuickAccessView.kt`.
- The same Core component is hosted by `HomeFragment` and `CPianoFragment`; do not create separate Home/CPiano implementations or move the shared component into the app module.
- In portrait Home, the vertical list order is: brand mark, CPiano, quick instrument strip, octave slider, Library shortcuts, then Home sections.
- In landscape Home, the quick instrument strip is hosted in `landscapeInstrumentQuickAccessContainer` above the octave slider in the right-side Library panel.
- On the dedicated CPiano screen, the order is toolbar, flexible piano, quick instrument strip, then octave slider.
- All five entries currently use the shared `ic_piano` icon. Keep this until distinct instrument artwork is explicitly requested.
- Labels and confirmation Toast messages are localized in Core resources (`values/strings.xml` and `values-fa/strings.xml`).

#### Instruments and selection behavior

The left-to-right order is fixed (the component uses LTR item ordering even in RTL locales):

| Instrument | GM program (zero-based) |
|---|---:|
| Violin | 40 |
| Flute | 73 |
| Grand Piano | 0 |
| Marimba | 12 |
| Vibraphone | 11 |

- Selecting an item sets that General MIDI program on FluidSynth channel 0 through `InstrumentProgramState.select(program)`, shows the matching localized “loaded” Toast, and notifies the hosting screen.
- `InstrumentProgramState.channelZeroProgram` is the shared in-memory selected-program value used to initialize/synchronize Home and CPiano. CPiano also saves/restores its own selected program across Fragment recreation.
- These shortcuts select a preset/program from the currently loaded SoundFont. They do **not** load a separate SF2 file per instrument and do not change the selected SoundFont bank.
- The strip currently targets channel 0. Do not silently apply its selection to every score track or to other FluidSynth channels. Score-part instrument overrides remain track-specific.
- When the user changes the SoundFont through the SoundFont picker, that operation is separate from selecting a quick GM program. Preserve this distinction in UI, state, and documentation.

#### Change-safety and validation

- Keep the reusable component in Core and keep screen hosting/callback state in the app module.
- Preserve the exact order, GM program numbers, localized labels/Toasts, 72dp component height, and shared channel-zero selection behavior unless explicitly changed.
- Validate selection and audible preset changes on Home and CPiano, state synchronization between those screens, portrait and landscape placement, and interaction with the More Sheet instrument picker.
- A Toast confirms the selection action was issued; do not treat it alone as proof that an SF2 bank was newly loaded or that every preset has been acoustically validated.

## 6. Backend and API contract

### 6.1 Server-side ownership

The Android app communicates with the deployed Scorika backend over HTTP. It does not execute PHP files locally and must not bundle server credentials.

The relevant server files in this repository are:

- `webapp/s_api.php` — server-side request routing, database access, and JSON response generation. Its header identifies `scorikai.sql` as the canonical database schema and states that API response fields must remain aligned with the Web and Android clients.
- `webapp/index.php` — Web App entry point and HTML shell. It defines `S_BOOT`, loads hosting-side dependencies (`head_inc.php`, `db.php`, and `auth.php`), and invokes the API handler before emitting the page markup. It is also the Web App client context for understanding how the browser calls the API; it is not an Android UI template.

The current checked-in `index.php` bootstrap includes `int/s_api.php`, while the repository file shown here is `webapp/s_api.php`. The Web App policy also records this include-path discrepancy. Do not silently change or assume the deployed hosting layout: verify the actual deployment mapping before modifying the include or documenting a definitive URL.

### 6.2 API contract rules

- Treat `webapp/s_api.php` and the database schema `scorikai.sql` as the server-side sources of truth for routes, request parameters, authentication, SQL meaning, and response fields.
- Read `webapp/index.php` when the browser caller, bootstrap, session initialization, or Web App request behavior is relevant. Do not infer the full server behavior from the page shell alone.
- Before adding or changing an Android API call, inspect the current PHP route and the Web caller. Confirm HTTP method, path/query parameters, request envelope, authentication requirements, response shape, pagination, and error behavior.
- Reuse the deployed production API host and existing routing convention found in the current Android network configuration and hosting setup. Do not invent a hostname, alternate domain, route, or fallback host.
- JSON is the shared client/server interface. API responses must remain machine-readable and must not be mixed with HTML.
- Do not let Android and Web silently interpret the same field or ID differently. A shared contract change requires coordinated updates to PHP, Web, Android DTOs/mappers, and the relevant policy documents.
- Public item IDs use the fixed offset defined by the PHP API. Convert IDs only at the server/database boundary as the existing contract requires; do not independently change or reinterpret the offset in Android.
- Content status values are server-owned: `0` inactive, `1` normal active, `2` top, and `3` promoted. Keep these values consistent with PHP and do not replace them with client-only flags.
- Do not alter the database schema or JSON stored in `*_data` columns without checking `scorikai.sql` and the PHP queries that read/write those columns.

### 6.3 Known API surface documented by the PHP handler

The current `s_api.php` header documents the following route families. Reopen the implementation before relying on any individual request detail:

- Main content API (`?_qjs=ep`): Book, Song, and Author list/detail routes, including `resq`, `top`, `promoted`, and ID-based details.
- Unified search: `/search/{term}`, returning `songs[]`, `books[]`, and `authors[]` summaries.
- List pagination: `page` and `per_page`; the handler uses an extra row as a `has_more` sentinel. Clients display only the requested page size and request later pages explicitly.
- User authentication (`?_qjs=ual`): login/registration, email verification, password reset, profile/email changes, session refresh/logout, and device listing/revocation. Requests use the action-based contract documented in PHP.
- User account content (`?_qjs=uac`): favorites and playback history. The PHP header documents Song=0, Book=1, Author=2 for favorites and Song-only playback history. Sync operations merge additively.
- Instrument catalog (`?_qjs=ins`): instrument rows with decoded `data` metadata.

This list is a navigation aid, not a substitute for reading the current route implementation. Do not assume that a route exists, is public, or has a particular HTTP method merely because it appears in this summary.

### 6.4 MusicXML source contract

The current public song response contract uses `xmls` as the MusicXML source field.

- Android and Web clients must consume `xmls`; do not introduce or revive a duplicate public `xml` field.
- The database representation remains the `xml` array inside `song_data`; the public API maps it to `xmls`. Do not rename the database JSON key as part of a client contract change.
- Preserve the order of the `xmls` array.
- Treat entries as alternative MusicXML source files unless the server contract explicitly defines another meaning. Do not concatenate or merge alternative files.
- If a client selects a default source, it must do so deterministically and handle missing/empty/invalid entries through an explicit error or fallback path. Do not issue a request for a missing filename.
- The current Web App policy documents that its implementation chooses the first usable filename and loads one MusicXML document at a time. Android may have its own source-selection/download lifecycle, but it must preserve the same meaning of the shared field.
- Any future source-selection UI or metadata (hash, revision, validators, etc.) must be added through an explicit shared API contract rather than client-only assumptions.

### 6.5 Canonical content item contract (Author, Book, Song)

Scorika's catalog has exactly three content item types: **Author**, **Book, and Song**. These are the only catalog entities. Do not introduce Parent, Album, Playlist, or another catalog item type as a peer content entity unless the product owner explicitly approves a change to this contract. UI groupings, relationship summaries, MusicXML parts/staves, and local playback records are not additional catalog item types.

#### Shared public item fields

The canonical source is the current PHP implementation in `webapp/s_api.php`; the database schema in `scorikai.sql` remains authoritative for storage and relationships.

- `id`: public item ID. PHP returns the database ID plus the fixed public offset. Treat it as an opaque public identifier in clients; do not apply the offset again outside the server/database boundary.
- `name`: canonical database name and legacy/default display value. It is not a substitute for localized names.
- `names`: optional language-to-name object from the item's `*_data.names` JSON. It may be absent or empty.
- `url`: readable slug derived from `name`. It is descriptive, not an identifier or lookup key.
- `meta`: item metadata object. Its contents vary by item type; preserve unknown fields where the existing cache/model supports them.
- `full`: detail-expansion marker returned on the full Author, Book, and Song detail records. It is not a content type or a substitute for checking required fields.

The PHP API currently emits summary arrays for list/search routes and a named wrapper for ID detail routes: `{book: ...}`, `{song: ...}`, or `{author: ...}`. Unified search returns `{q, songs[], books[], authors[], pagination}`. Do not normalize these response envelopes by inventing another public shape.

#### Localized title rule

- The shared Core contract is `LocalizedTitle`; use its computed `title` property or the top-level `resolveLocalizedTitle(names, language)` function. Do not implement per-screen or per-model title resolvers.
- Resolve from `names` in this order: exact selected app language, its base language when applicable, `en`, then the first non-blank value in the map.
- The default language is `AppState.language`; an explicit language argument may be supplied for deterministic callers/tests. Normalize keys case-insensitively and treat underscore and hyphen separators equivalently.
- If `names` is missing, empty, or contains no non-blank value, the shared resolver returns an empty string. It does not fall back to the legacy singular `name`.
- Keep `name` as a compatibility/API field where needed, but do not use it to override `names`. If a UI element requires a title after resolution, apply an explicit UI fallback to the item's stable `id`.
- Do not mutate the `names` map during resolution.

#### Author

- Summary fields: shared fields plus `meta` and optional `names`.
- Current PHP Author `meta` may contain `act`, `des`, `tmb`, `pic`, `tmv`, `cvr`, `art`, `ytm`, `ins`, `tlg`, and `gal`. Optional fields must not be assumed present.
- Full Author detail adds `books[]`, `songs[]`, and `full: true`.
- Author-to-Song membership is the direct `song2author` relation. Never infer that a Song belongs to an Author merely because the Song appears in one of that Author's Books.

#### Book

- Summary fields: shared fields plus `meta`, optional `names`, `seller[]`, and `authors[]`.
- Current PHP Book `meta` may contain `act`, `des`, `tmb`, `pic`, `ins`, and `adu`.
- Each `authors[]` entry is a compact Author summary; it is a relationship representation of Author, not a fourth item type.
- Full Book detail adds `songs[]` and `full: true`. Songs are ordered by the Book-to-Song track relation (`book2song.trk_num`, then Song ID).
- Do not infer Book authorship from unrelated Song relationships.

#### Song

- Summary fields: shared fields plus `meta`, optional `names`, `xmls[]`, `lrc[]`, `ins[]`, `seller[]`, `books[]`, and `authors[]` as emitted by the current PHP summary builder.
- Current PHP Song `meta` may contain `act`, `type: "song"`, `des`, `dur`, `adu`, `tmb`, and `pic`.
- `xmls[]` contains MusicXML source filenames; preserve its order and treat entries as alternative source files, not fragments to concatenate. `lrc[]` contains lyric entries and `ins[]` contains instrument IDs.
- `books[]` and `authors[]` are relationship summaries. Song-to-Author membership comes only from the direct `song2author` relation; do not inherit authors from linked Books.
- Full Song detail adds `full: true`; its relationship summaries remain summaries and must not recursively expand into an unbounded object graph.
- Song is the only catalog item with score/MusicXML playback semantics and the only item currently used by account playback history.

#### Status, lists, and account type values

- `meta.act` reflects the server-owned status: `0` inactive, `1` normal active, `2` top, `3` promoted. Do not replace it with client-only flags.
- Public list selectors are `latest` (all active records), `top` (act=2), and `promoted` (act=3) for each of the three item types.
- Paginated list/search requests use `page` and `per_page`; the API fetches one extra row as the `has_more` sentinel. Clients display only the requested page size.
- Account favorite type values are Song=0, Book=1, Author=2. Account playback history is Song-only (type=0).
- The public JSON field names above are the PHP contract. Android DTO/domain/persistence classes are adapters, not permission to invent or rename server fields.

#### Explicit exclusions and current Android alignment note

- There is no Parent or Album catalog item in the Scorika content contract. Do not model `parents[]`, `ParentMini`, `AlbumMini`, or equivalent peer entities.
- The current PHP Song response uses `xmls`, `lrc`, and `ins`. Re-check the current Song DTO/mapper before relying on their end-to-end mapping: the existing Android DTO still contains legacy `sources`, `lyrics`, and `trk` properties, and the current Song mapper does not yet map the PHP `xmls`/ `lrc`/ `ins` fields into the Song domain model. This is a known DTO/mapping alignment task, not a reason to change the PHP contract.
- Keep API DTOs, domain models, and Room entities separate where the architecture already does so. Relationship summaries must be mapped to the same three canonical item types and stored by their public IDs.

## 7. Data, persistence, and offline behavior

- Keep API DTOs, domain models, and persistence entities distinct where the existing architecture separates them.
- Use Core for reusable music/domain persistence and repository contracts; keep screen-specific display state in the mobile module.
- Do not duplicate the server's canonical IDs or database meanings in independent Android-only mappings.
- Preserve locally available user data when a request fails. A transient network/API error must not be treated as permission to erase local content.
- Do not claim that a feature is offline-capable unless the relevant source files and behavior actually provide it.
- Do not introduce a second cache or repository path before checking the existing Core contract.
- Room schema changes require an explicit migration. Never use destructive migration to hide a schema mismatch or discard user data.
- Keep imported source files, parsed score state, and user edits conceptually distinct. A user edit must not silently overwrite the original imported source.
- Define file naming, atomic writes, validation, cleanup, and recovery before changing MusicXML download/storage behavior. A partial download must not be mistaken for a complete source file.

### 7.1 Recently opened Songs and Home history

- A catalog Song is added to the local Recently Played row only after its MusicXML document has loaded successfully and the playback plan has been built. Merely tapping a Song card, opening a route, or encountering a failed/empty MusicXML source must not create a history entry.
- Record Song history in the existing Room playback_history table through PlaybackHistoryRepository.record, using ContentType.SONG.value and the local anonymous profile key userId = 0, consistent with the current Home history observer.
- Song IDs used by this table are numeric Long media IDs. Do not silently coerce arbitrary/non-numeric identifiers into a different ID.
- Reopening a previously recorded Song updates its lastPlayed timestamp; the existing unique key (mediaId, type, userId) keeps one row per Song/profile.
- Home's HomeRepository.observePlaybackHistorySongsRow() observes Room reactively. A successful history write should therefore update the Home Recently Played row without a separate Home refresh or a server request.
- History persistence is secondary to score access: a Room/history write failure must not prevent a successfully loaded score from being displayed or played. Cancellation must still propagate normally.
- Keep this local Home history behavior distinct from account playback-history synchronization. Do not add a server request or change the API contract unless a separately approved feature requires account sync.

### 7.2 Song and Book seller links
- Song and Book API records may expose a top-level `seller` array. Each entry contains a localized `name` map and a direct `url`; do not move this field into `meta` or infer sellers for Authors.
- Preserve seller data through Core DTOs, domain models, and Room cache rows. An omitted `seller` field in a partial response must not erase a previously cached seller list; an explicit empty array is authoritative.
- Room seller columns require a forward migration and must default to an empty JSON array so existing installations retain their cached Songs and Books.
- In the mobile More sheet, show the localized Buy action only for Song/Book records with a usable seller URL. Resolve the seller name using the current app language, then English as the fallback.
- Opening a seller URL must preserve its existing query parameters and set `utm_source=scorika`. Open the external destination through Android's normal URL handler; do not embed a browser in the app.

### 7.3 Book and Song audio download links (`meta.adu`)

- The public Book and Song responses may expose `meta.adu` as a relative audio-download path (for example, `album/11210704`). Preserve the path exactly through the existing DTO/domain/Room metadata flow; do not reinterpret it as a Scorika API URL or store a rewritten absolute URL.
- Book metadata is already retained as a generic map; `BookEntityMapper` must preserve the cached `adu` entry when an incoming partial `meta` map omits or blanks it. Song metadata uses `MediaMeta`; its `adu` property and metadata merge must preserve a previously cached value when a partial response omits or blanks it.
- Build the external audio destination using the fixed Hamrahang base `https://hamrahang.ir/` plus the relative `adu` path. This base is independent of Scorika's app/API base URL. Reject malformed or absolute values rather than allowing `adu` to redirect to an unrelated host.
- Add `utm_source=scorika` using the same attribution convention as existing seller links. Preserve other query parameters and repeated values, and ensure `utm_source` appears only once.
- In More, show the localized Core `audio_download_file` action with the Core `ic_audio` icon only for Books and Songs when `AudioDownloadLink.fromRelativePath(meta.adu)` returns a usable destination. In the main More menu it appears immediately after Buy (when Buy is available), before the current-item destination and related-catalog rows. Tapping it opens the existing audio-download landing-page flow; it does not open the seller panel.
- On Book detail only, show a circular `ic_audio` shortcut immediately after the existing Buy shortcut when `meta.adu` is usable. The new shortcut opens the same direct audio URL; it must not open More or change the existing Buy-to-seller-panel behavior. Keep the portrait and landscape layouts aligned with their existing Buy shortcut dimensions.
- This uses the existing JSON `meta` columns in Room; it does not require a database schema migration. No PHP route or database schema change is implied by this client-side consumption.

### 7.4 Catalog-item More sheet

The catalog-item More sheet is the shared contextual action menu for Book, Author, and Song items. Its implementation and navigation live in `MoreSheetDialogFragment`; keep the item-specific data/repository work in Core and the menu, subpages, and Android navigation in `:app-mobile`.

The header title must use the catalog model's shared `LocalizedTitle.title` value for Song, Book, and Author (selected app language with the standard fallback chain); use the incoming item title only as a temporary display/fallback when catalog resolution is unavailable. The subtitle must use localized singular type labels (`Song`, `Book`, or `Author`), never the raw API key.

Show the localized item type and applicable catalog counters together on one horizontal, center-aligned subtitle row. Separate type and counters with a middle dot. Each counter must be a centered number-and-icon pair with consistent spacing: Book shows its Song count (`ic_song`); Author shows Song count followed by Book count (`ic_song`, then `ic_book`); Song shows no catalog counters. Use the same repository relationships and filtering as Collection Detail (`Book.songIds`; `Author.bookIds` and Author-related Songs filtered by `song.authorIds`). Omit zero-valued counters; when no positive counts exist, show only the localized type. Keep all elements vertically centered on the same line.

The More header must use the canonical source resolver and presentation rules in `docs/IMAGE_POLICY.md`, through `ImageResolver.song`, `ImageResolver.book`, or `ImageResolver.author` and the shared `CardPlaceholders.loadArtwork()` pipeline. Preserve each item's required frame ratio and placeholder; do not introduce a More-specific source or crop rule.

**Main menu order and common actions**

Keep the following order. Hide conditional rows independently; do not insert placeholders for unavailable actions.

1. **Bookmark / Bookmarked** — first row for all three item types. It toggles the existing account favorite state through `AccountFavoriteManager`. The icon and localized label must reflect the same saved state. Author uses the localized Follow / Following wording for this same favorite state; do not create a separate follow/subscription mechanism. The action requires a valid positive numeric catalog ID.
2. **Buy** — only for Book and Song, and only when at least one seller has a nonblank usable URL. It opens the seller subpage in the same More sheet; it does not immediately launch a seller URL.
3. **Download audio file** — only for Book and Song when `AudioDownloadLink.fromRelativePath(meta.adu)` resolves to a usable destination. Keep it immediately after Buy when Buy exists; if Buy is absent, it is the first applicable row after Bookmark. It opens the existing audio-download landing-page flow directly, not the seller subpage.
4. **Go to {item title}** — always present for a valid Book, Author, or Song item. Use the matching Core icon (`ic_book`, `ic_author`, or `ic_song`) and the localized item title; use the stable item ID only when the title is empty. Clicking dismisses More and navigates to Book Detail, Author Detail, or the Song MusicXML player respectively. For Song, preserve the current MusicXML autoplay preference when opening the player.
5. **Related catalog destinations** — add only the rows whose related records successfully resolve; their exact behavior and item-specific rules are below.
6. **Share** — available for all three item types. Open Android's standard text-share chooser with the item title and canonical public URL in the form `https://scorika.ir/{type}/{id}`, where `type` is the item's API key.
7. **Report** — currently visible for all three item types, but reporting is not implemented. Tapping it displays the localized unavailable message; do not claim that a report is submitted or add a backend request without a separately approved implementation.

**Related Books and Authors**

- **Song → Books:** resolve the Song's `bookIds` through `BookRepository`. Show one row per resolved Book, after the current-item destination and before Share/Report. Use Core's `ic_book` icon and the localized label **Go to {book title}**. Resolve the title through the shared `LocalizedTitle.title` contract (selected app language, base language, English, then first nonblank translation); use the Book ID if the result is blank. Tapping a row dismisses More and opens that Book's detail directly. Do not turn these rows into a checkbox, selection list, or intermediate chooser.
- **Book and Song → Authors:** resolve their `authorIds` through `AuthorRepository`. If at least one Author resolves, show one **Go to Authors** row after any Song-related Book rows and before Share/Report. Do not create one Author row per author in the main menu. Tapping **Go to Authors** replaces the menu body with a localized Authors subpage in the same sheet. Each Author row uses Core's `ic_author` icon and the shared `LocalizedTitle.title` resolver, with the Author ID as the empty-title fallback. Tapping an Author dismisses the sheet and opens that Author's detail. The subpage Back action returns to the same item's More menu and reloads its related rows. Its Back icon first follows the selected app language's auto-mirroring, then is reversed once more for this Authors subpage only; all other More-sheet Back icons retain normal localized direction.
- **Author item:** the current implementation does not add related Book or Song destination rows to the Author More menu. Do not infer or add them as part of this contract.
- Preserve the source relationship order when rendering resolved related records. A missing or failed optional related record must not prevent the rest of the More menu from appearing. Do not show an empty **Go to Authors** row or unresolved Book row.

**Seller subpage and external navigation**

- The Buy row opens a seller subpage within the existing More sheet, listing only sellers with a nonblank URL. Use the Core seller icon and localized seller names. Resolve seller names using the current app language, then English, then the first nonblank supplied name; if none exists, use the URL host, with the localized Sellers label as the final fallback.
- Tapping a seller validates that its URL uses HTTP or HTTPS, preserves existing query parameters (including repeated values), and ensures `utm_source=scorika` appears exactly once. Open it through Android's normal external URL handler; do not embed a browser.
- The seller subpage Back action returns to the same item's More menu and restores its related rows. Keep this separate from the direct Download audio file action and from the Book detail Action Row's Buy shortcut behavior.

**Shared implementation constraints**

- Song and Book More actions use the same canonical root-level `seller[]` and `meta.adu` fields documented in sections 7.2–7.3. Never infer seller/audio data for Author.
- Load related records through the existing Core repositories and their cache-first/ensure-cache behavior. Do not add a parallel API client, duplicate title resolver, or menu-specific relationship database.
- Keep all user-facing labels and accessibility text localized through existing resources; do not hardcode translated strings. Use `LocalizedTitle.title` for related Book and Author names, with ID fallback at the UI boundary.
- Keep the same action semantics when More is opened from a card or from the player. The current item type and ID must remain the context for every action; do not confuse tapping a media card (which follows its normal card navigation) with tapping that card's More button.
- Preserve the More sheet's shared native presentation and in-sheet Back navigation. Do not create separate Book, Author, and Song menu implementations.
- The shared `setHeaderBackAction` helper accepts `reverseAfterLocalization: Boolean = false` and `onClick: (() -> Unit)? = null`. A missing callback hides the Back button and clears its click action; a supplied callback shows it. When clearing the callback, call `setHeaderBackAction(onClick = null)` with the named argument. Do not pass positional `null`: the first parameter is the non-null Boolean reversal flag, so positional null is a Kotlin compile error. Keep `reverseAfterLocalization = true` limited to the Authors subpage, where the already auto-mirrored localized Back icon is intentionally reversed once more; reset to the normal direction for every other More-sheet state.

## 8. Mobile UI and interaction

- Android mobile is touch-first. Use native Android controls, touch targets, scrolling, and the existing app navigation patterns.
- Keep screen-specific UI in `:app-mobile`; do not put Activities, Fragments, or Views into Core.
- Preserve the existing app shell and circular piano widget when adding score screens.
- Support phone and tablet sizes and both portrait and landscape layouts unless a specific screen has an explicitly approved constraint.
- Do not impose an orientation lock to work around responsive-layout issues. Configuration changes must preserve meaningful navigation, score, editor, and playback state.
- Respect RTL/LTR using start/end-aware layout and direction-aware text alignment.
- Keep visual changes local to the feature being changed. Do not redesign global theme, typography, spacing, or navigation to solve a local issue.
- Provide accessible labels for icon-only actions and meaningful touch targets for score controls.
- Score selection, measure selection, note interaction, and track controls must remain distinct actions with clearly defined state effects.

### Adaptive window, navigation rail, and landscape menu

- The Activity measures the available app window through `WindowInfoProvider`; do not treat the physical display resolution as the usable content size.
- In landscape, the app uses the full app window and keeps the 64dp navigation rail on the left. The rail provides Back when applicable, the Menu button, the Songs shortcut, and the conditional synthesizer-settings shortcut.
- Expanded-width windows also use the side navigation rail in portrait. Compact and Medium portrait windows use the bottom navigation bar.
- The landscape Menu button opens the shared native `MoreSheetDialogFragment` in navigation-menu mode. Do not create a separate navigation-menu dialog or a second menu implementation.
- In landscape, the sheet is positioned on the right side of the window and occupies the content area to the right of the 64dp rail; it must not cover the rail. It opens expanded to the available height. The rail remains available while the panel is open.
- The navigation panel presents four evenly distributed horizontal destinations: Home, Live, Search, and Settings, each with its existing icon and localized label. Selecting a destination uses the Activity's existing navigation flow and then dismisses the panel.
- The navigation-menu state uses the localized Menu header and does not show item artwork, subtitle, metadata, or an in-sheet Back action. Keep this navigation menu distinct from contextual item More actions and instrument-option sheets, even though they share the same sheet host.
- Preserve the existing Back and dismiss behavior. Do not change the rail's destination order, menu entries, or panel geometry as an incidental screen-layout change.

### See All grid and list presentation

- Each See All section keeps its own default layout. The current list-by-default section IDs are `home_song`, `home_latest_songs`, `home_history_songs`, `home_favorite_songs`, `home_latest_podcasts`, `home_favorite_podcasts`, `mobile_search_song`, and `mobile_search_podcast`. Other sections default to Grid.
- On a handheld device in landscape, a section whose selected layout is Grid is presented as a horizontally scrolling card carousel instead of a two-dimensional grid. This is a presentation adaptation; the section's selected layout remains Grid.
- Handheld portrait Grid remains a regular Grid. Tablet Grid remains a regular Grid in both portrait and landscape. A section selected as List remains a vertical List in every orientation and device class.
- The horizontal carousel uses the measured See All content viewport to size its cards, leaves part of the next card visible, and uses horizontal scrolling. Do not use fixed screen-pixel dimensions or change the underlying section data/order to achieve this layout.
- Automatic pagination must continue to work when the user scrolls horizontally as well as vertically. Preserve the current visible position when the presentation is rebound after a window/orientation change.
- Keep the existing layout-selection state separate from the effective presentation layout. Do not persist the temporary handheld-landscape carousel as a user-selected layout or force tablets into it.

### Browse tabs in handheld landscape

- Browse is the shared See All screen opened in Browse mode. Its three category tabs remain in this order: Songs, Books, Authors.
- Only when the measured window reports `deviceType == HANDHELD` and `isLandscape == true`, place those three tabs in the Browse toolbar row, immediately before the existing trailing toolbar action group and its List/Grid display toggle. This reclaims the separate tab-row height.
- In handheld portrait and on tablets in either orientation, keep the tabs in their existing full-width row directly below the toolbar.
- Preserve the selected tab, each tab's independent local filter query, tab order, and all existing category behavior when moving the TabLayout between parents during rotation or window resizing.
- Do not apply this Browse-specific placement to Search Results, taxonomy results, Home sections, or other See All usages.
- The current Browse toolbar has a List/Grid display-toggle action; it does not currently define a separate gear/settings action. Do not invent a new settings action as part of this layout-only change.

### Collection Detail screen

#### Screen identity and ownership

- The screen is implemented by `CollectionDetailFragment`:
  `android/app-mobile/src/main/java/ir/scorika/app/ui/collection/CollectionDetailFragment.kt`.
- Its view is defined in `fragment_collection_detail.xml`:
  `android/app-mobile/src/main/res/layout/fragment_collection_detail.xml`.
- This is a dedicated screen scenario, not merely a reusable header or a generic card-detail layout. Keep its screen-level behavior and layout decisions documented here rather than scattering them among unrelated UI rules.
- The Fragment is the shared detail surface for **Book, Author, and Song**. It receives only the item identity and kind through `collection_id` and `collection_kind`; it does not own or receive a playback queue.
- The supported kinds are `book`, `author`, and `song`. Keep their loading/mapping paths distinct; do not infer one kind from another or introduce a parallel detail Fragment without an explicit architectural decision.
- Keep Android presentation, view binding, orientation-specific layouts, and navigation in `:app-mobile`. Reuse Core/domain/data contracts and existing repositories rather than moving Android UI into Core.

#### Screen lifecycle and orientation

- The Fragment owns the loading, loaded-content, and error presentation. While data is loading, neither portrait content nor the landscape detail root should appear as loaded content; on success, reveal the layout for the current orientation; on failure, show the existing error state.
- Portrait uses the standard content scroll area and the MaterialToolbar. Landscape uses the dedicated two-column `landscapeRoot`: artwork on the left and the detail column in a scroll view on the right. The standard portrait toolbar is hidden in landscape.
- Preserve the current orientation handling through `applyOrientationLayout(...)` and the host configuration callback. Do not lock the device orientation or replace this responsive behavior with a forced orientation.
- Keep portrait and landscape view bindings synchronized from the same loaded item data. Visibility differences must not cause the title, subtitle, artwork, bookmark state, or item-specific actions to become stale after rotation.
- Collection Detail has no playback-queue responsibility. Song rows in its related lists open the native MusicXML (SML) player directly; they do not enqueue the Song. Do not add queue tokens, queue stores, or queue navigation to this Fragment. Any future queue feature must be designed at the app/player level, not inside Collection Detail.

#### Completed header contract — do not modify while working below it

This header is an approved and completed slice. The next implementation work may continue with the content below it, but must preserve this header exactly unless the user explicitly requests a header change.

**Portrait**
- Keep the standard MaterialToolbar visible at the top, with the existing Back navigation icon, collection title, and an always-visible More icon action.
- The toolbar More action uses the existing `ic_more` drawable and accessible `collection_more_options` label. It invokes the existing `showCollectionMore()` flow.
- Below the toolbar, the scrollable content begins with the artwork, centered horizontally. Its current size is 260dp × 260dp.
- Keep the collection title directly below the artwork. This content title is intentionally separate from the title shown in the toolbar; do not remove either title.
- Keep the subtitle directly below the content title and hide it when its value is blank.
- The portrait header order is: **Toolbar (Back, title, More) → Artwork → Content title → Subtitle → remaining detail content**.
- Do not place a second More button beside the portrait content title.

**Landscape**
- Hide the standard portrait MaterialToolbar completely. Do not add a replacement landscape toolbar or toolbar menu for More.
- Keep the two-column layout: artwork occupies the left column; detail information and scrollable content occupy the right column.
- The left column contains the artwork only. Do not move the title, subtitle, or More action below or around the artwork.
- At the top of the right column, place the collection title and More icon action together in one horizontal row. The title takes the available width; More remains beside it at the trailing side.
- The landscape More action uses the existing `moreLand` control and invokes the same `showCollectionMore()` flow as the portrait toolbar action. Do not create a separate landscape menu or a second More implementation.
- Place the subtitle immediately below the title/More row and hide it when its value is blank.
- The landscape header order is: **Left: Artwork | Right: Title + More → Subtitle → remaining detail content**.

**Shared header invariants**
- Bind the same collection title and subtitle values to the portrait and landscape header views. Preserve the actual subtitle semantics for each kind; for example, do not invent an Author subtitle when none exists.
- Both More entry points must continue to open the same existing collection More sheet. Do not duplicate its implementation or change its actions as part of header work.
- Preserve the current orientation switch: portrait uses the standard content plus toolbar; landscape uses the two-column landscape root with the standard toolbar hidden.
- Treat this header as frozen while implementing lower sections. Limit lower-section changes to the requested area and verify the diff does not alter header views, their ordering, toolbar actions, artwork placement, or the orientation switch.

#### Artwork presentation

- Use `docs/IMAGE_POLICY.md` for the canonical source, crop, aspect-ratio, and placeholder rules. Author Detail remains circular; Book Detail remains a 3:4 portrait frame and uses CENTER_CROP; Song Detail remains square with rounded corners and CENTER_CROP.
- Detail screens must call the same `ImageResolver` source functions and shared artwork-loading pipeline as other catalog surfaces. Do not create a screen-specific source resolver or a conflicting crop/fit branch.
- Keep only layout-specific frame dimensions local to `CollectionDetailFragment`; source selection and image transformation behavior remain shared.

#### Detail action row — Bookmark/Follow label, counters, Buy, and Audio

The action row is the first section below the title and subtitle in the detail content. It is present for Book, Author, and Song, and uses the same logical arrangement in portrait and landscape. Do not create separate action semantics or ordering for the two orientations.

**Shared layout and ordering**

- Keep one horizontal action row directly below the title/subtitle block. In portrait it follows the artwork and content title/subtitle; in landscape it appears in the right-hand detail column below its title/subtitle, opposite the artwork column.
- On the leading side, place the Bookmark control first. Immediately after it, show the applicable item counters, when present.
- Keep a flexible spacer between the leading controls and the trailing actions.
- On the trailing side, place Buy first and Audio immediately after Buy. Hide each trailing action independently when its item-specific availability condition is not met.
- Keep the Bookmark control 48dp high in both orientations. The circular Buy and Audio shortcuts are 48dp × 48dp in portrait and 56dp × 56dp in landscape. Preserve these dimensions rather than normalizing them as an incidental refactor.
- Keep the same action order, labels, visibility rules, and state in portrait and landscape. Rotation must not leave one orientation with stale bookmark state, counters, or shortcut visibility.

**Bookmark state and item-specific localized label**

This is one account-favorite/bookmark mechanism for all three catalog item types. Author Follow is only the user-facing wording for the same Author bookmark state; there is no separate Follow feature, subscription, or second persistence mechanism.

- **Book:** use the localized `collection_bookmark` label when not saved and `collection_bookmarked` when saved (English: **Bookmark / Bookmarked**).
- **Author:** use the localized `author_follow` label when not saved and `author_following` when saved (English: **Follow / Following**). These labels describe the same bookmark/favorite state; do not implement an independent follow action.
- **Song:** use the localized `collection_bookmark` label when not saved and `collection_bookmarked` when saved (English: **Bookmark / Bookmarked**).
- Use the existing bookmark outline/filled icon state. The visible text and icon must reflect the same saved state for both orientation bindings.

**Item counters beside the Bookmark control**

- **Book:** show the number of Songs belonging to the Book, with the existing Song icon. Do not show a zero counter.
- **Author:** show the Song count followed by the Book count, each with its corresponding existing icon. Omit each zero-valued counter independently.
- **Song:** do not show a collection counter in this row. Its play count and duration remain metadata in the title/header metadata area, not action-row counters.
- Keep the current compact number formatting and icon treatment. Do not move these counters to the trailing side or replace them with new buttons.

**Trailing Buy and Audio shortcuts**

- **Book — Buy:** show the circular localized Buy shortcut only when the loaded Book has at least one seller entry with a non-blank URL. It opens the existing seller panel through `MoreSheetDialogFragment` with the Book context and seller list. Do not create a second seller list, URL-opening implementation, or attribution mechanism.
- **Book — Audio:** show the existing circular audio-download shortcut only when `AudioDownloadLink.fromRelativePath(book.meta["adu"])` resolves the supplied value to a usable audio destination. It opens the existing audio-download landing-page flow; preserve its URL resolution and app-link handling. It must not open More or change Buy's seller-panel behavior.
- **Author:** do not show Buy or Audio in this action row.
- **Song:** do not show Buy or Audio in this action row. Song-specific Buy/Audio actions available from the existing More sheet remain separate from this row and must not be used to change its visibility rules.
- Preserve the existing green circular Buy treatment, localized Core `Buy` string, Audio icon/background, and accessible click behavior. Do not introduce hardcoded translated text or a new visual treatment.

**Action-row summary**

| Item | Bookmark control text (English) | Counter beside Bookmark | Buy | Audio |
|---|---|---|---|---|
| Book | Bookmark / Bookmarked | Song count | When at least one seller has a non-blank URL | When `meta.adu` resolves to a usable audio destination |
| Author | Follow / Following | Song count + Book count | Hidden | Hidden |
| Song | Bookmark / Bookmarked | None | Hidden in this row | Hidden in this row |

**Current item capabilities and API data used by these actions**

The following table distinguishes the fields supplied by the PHP catalog API from the actions exposed in the detail Action Row. `seller` is a top-level item field; it is not part of `meta`. The audio path is `meta.adu`.

| Item | Relevant API data | Action Row Buy | Action Row Audio | Existing More-sheet actions |
|---|---|---|---|---|
| Book | Top-level `seller[]` (localized `name` map and direct `url` per seller); `meta.adu` (relative audio-download path) | Visible when at least one `seller[]` entry has a usable, nonblank `url`; opens the existing seller panel with the Book and its seller list. | Visible when `meta.adu` resolves through `AudioDownloadLink.fromRelativePath(...)` to a usable destination; opens the direct audio-download flow. | Buy uses the seller list; Audio is available when `meta.adu` is nonblank and usable. |
| Author | No `seller[]` or `meta.adu` action contract; neither field is emitted for Author by the current PHP item builder. | Hidden. | Hidden. | No seller Buy or audio-download action. |
| Song | Top-level `seller[]` (localized `name` map and direct `url` per seller); `meta.adu` (relative audio-download path) | Hidden in this row, even when seller data exists. | Hidden in this row, even when `meta.adu` exists. | Buy is available when a seller has a usable URL; Audio is available when `meta.adu` is nonblank and resolves to a usable destination. These More-sheet actions are intentionally independent of Action Row visibility. |

- Keep the field locations exactly as returned by the API: `seller[]` at the item root and `adu` inside `meta`. Never read `meta.seller` or a top-level `adu`.
- Each seller entry contains a localized `name` map and its direct `url`. Seller names resolve using the selected app language, then English as fallback. A seller URL is opened with the existing attribution behavior (`utm_source=scorika`) and Android's normal URL handler.
- `meta.adu` is a relative path, not an absolute URL and not a Scorika API endpoint. Resolve it using the fixed Hamrahang base `https://hamrahang.ir/`, validate it through `AudioDownloadLink.fromRelativePath(...)`, and preserve the existing `utm_source=scorika` attribution behavior.
- The Book Action Row buttons and the Song More-sheet actions must continue to use these same canonical fields and existing flows. Do not duplicate seller/audio URL construction or conflate More-sheet availability with Action Row visibility.

#### Book Detail — related Authors section

Book Detail also has a separate **Authors** section for the Authors associated with that Book. This is distinct from the Author Detail Books/Songs vertical lists described below.

- **Visibility condition:** show the Authors section only when the Book resolves to at least one related Author record. The implementation maps the resolved Authors to distinct cards and hides the complete section in both orientations when that card list is empty; do not show an empty Authors heading or RecyclerView.
- **Data source:** load the Book's related Author records using the Book's `authorIds` through `AuthorRepository.getByIds(...)`. Do not infer Authors from the Book title, its Songs, or another relationship.
- **Placement:** the section appears after the optional Lyrics section and before the About section in the detail content. Preserve this relative order in both portrait and landscape layouts.
- **Section title:** use the localized `collection_authors_title` resource in both orientations.
- **Presentation:** this is a horizontal, circular Author-card row, not a vertical `MediaListAdapter` list. Represent it as a `HomeSection` with `PlaybackSource.HOME` and `CardStyle.CIRCLE`, and render it with the existing Home `CardAdapter` from `android/app-mobile/src/main/java/ir/scorika/app/ui/home/CardAdapter.kt`. The row uses `item_card.xml` and a horizontal `LinearLayoutManager`; card widths are calculated with `CardMetrics.visibleCards(..., CardStyle.CIRCLE)` and corrected after measurement.
- **Card content and interaction:** each distinct Author card uses the Author ID, localized display title (falling back to the ID), and `ImageResolver.authorThumb(author.meta)`. Tapping a card opens that Author's Collection Detail. Keep the circular artwork/placeholder behavior supplied by the existing Home card pipeline; do not substitute the vertical media-list row or create a separate Author adapter.
- **Orientation:** maintain separate portrait and landscape RecyclerViews (`authorsCards` and `authorsCardsLand`) under the corresponding section containers. Bind the adapter only to the currently visible orientation and preserve measured card sizing when switching orientation.

#### Related Books and Songs list sections

CollectionDetailFragment presents related catalog items as native vertical list sections. These sections are part of the detail screen content below the header and action row; they are not the horizontal Author artwork/card section and must not be documented as grid cards.

**Which sections appear**

- **Author Detail:** show a **Books** section when the Author has one or more related Books, and a **Songs** section when the Author has one or more directly related Songs. Each section is independently conditional; do not show an empty section.
- **Book Detail:** show a **Songs** section when the Book has one or more related Songs. Do not add a Books section to Book Detail.
- The section titles use the localized Core string resources Books and Songs. Keep the same localized title in portrait and landscape.
- Author Songs must be filtered using each Song's own Author relationship (song2author / the mapped authorIds). A Book's Author relationship must not implicitly make all Songs in that Book appear as Songs belonging to the Author.
- When the underlying related-item collection is empty, hide that section's title, search field, empty-state label, and RecyclerView. A query that returns no matches is different: keep the section context and show its no-results message.

**Section-local search**

Each list has its own in-memory search state and input:

- Author Books and Author Songs have independent queries. Book Detail has its Songs query.
- Search filters only the already-loaded cards belonging to that one section. It does not issue a global search request, call the API, or change another section's results.
- Matching uses the card title, subtitle, searchText, and item ID. The query is normalized and split into tokens; every non-empty token must match the normalized searchable text. Preserve the current normalization behavior for diacritics/combining marks, Arabic vowel marks and tatweel, Arabic/Persian character variants, Persian/Arabic digits, case, and whitespace/punctuation.
- Clearing the query restores the full original list. When a non-empty query has no matches, hide that list's RecyclerView and show the localized collection_search_no_results message; do not hide the entire section.
- Portrait and landscape inputs for the same section mirror each other's text and selection behavior. The Books query and Songs query remain separate from one another.
- The search field is a section-local TextInputLayout with outlined box styling and clear_text end icon. Keep its visual treatment consistent with the existing Browse internal-search field (SeeAllFragment, browseSearchBox / browseSearchInput, and the corresponding fragment_see_all.xml layout). This is a UI/style reference, not a shared search-engine claim: Collection Detail currently owns its own inputs and filtering implementation.

**Browse search reference and current implementation boundary**

- Browse's already-loaded-card filter is implemented in SeeAllFragment.filterBrowseCards() and normalizeBrowseText(). Its search field is browseSearchBox / browseSearchInput in fragment_see_all.xml.
- Collection Detail's corresponding implementation is local to CollectionDetailFragment: bindSearchInputs(), onBookSearchChanged(), onSongSearchChanged(), applyBookFilter(), applySongFilter(), filterCards(), and normalizeFilterText().
- These are separate implementations today. Do not describe Collection Detail as calling Browse's functions, sharing its Search Engine, or using the global SearchViewModel / Core SearchCoordinator. The global search coordinator handles catalog/API search and is a different flow from these local list filters.
- When updating either screen, preserve the distinction between local filtering of loaded cards and global/API search. Keep the Browse search appearance as the visual reference without coupling the two screens' view or state lifecycles.

**List construction, row presentation, and interactions**

- Build each section as a HomeSection containing HomeCard entries, then display it with the existing MediaListAdapter in a vertical RecyclerView using LinearLayoutManager. The adapter is android/app-mobile/src/main/java/ir/scorika/app/ui/home/MediaListAdapter.kt; the row layout is android/app-mobile/src/main/res/layout/item_media_list.xml.
- Author Books use `CardStyle.BOOK`; Songs use `CardStyle.SQUARE`. The section's source and card kind must remain correct so row sizing, placeholders, navigation, and More-sheet behavior identify the item type correctly.
- Preserve catalog artwork shape across every catalog surface and layout: Book sections in Browse and Search use `CardStyle.BOOK` in both Grid and List; Bookmarks retain `CardStyle.BOOK` in Grid and a 3:4 portrait row in List. Song remains square and Author remains circular.
- `MediaListAdapter` must identify a Book row from `HomeCard.catalogKind == CatalogItemKind.BOOK`, not from `PlaybackSource` or a null content type. The source describes where a section came from; `catalogKind` describes what the card represents. Keep row dimensions, placeholders, and navigation based on the actual catalog kind.
- Each row is 76dp high and presents Artwork, a one-line title, an optional one-line subtitle, and the More action. Preserve the existing compact row background, spacing, typography, and truncation.
- **Book Artwork:** use a 3:4 portrait box (57dp × 76dp at the current row height) with CENTER_CROP, rounded corners, and the Book placeholder.
- **Song Artwork:** use a square 76dp × 76dp box with CENTER_CROP and rounded corners, plus the Song placeholder.
- Artwork sources, crop transformations, and placeholders must follow `docs/IMAGE_POLICY.md`; loading and transformations go through `CardPlaceholders.loadArtwork()` and placeholder selection through `CardPlaceholders.drawable()`. Do not add a second image-loading/cropping pipeline for these lists.
- Tapping a Song row opens the existing Song MusicXML player flow. Tapping a Book row opens Book Detail. The row's More button opens MoreSheetDialogFragment.showForCard(...) for that exact card and section. Preserve the distinction between tapping the row and tapping More.

**Planned search consistency work**

Browse and Collection Detail currently contain separate implementations of substantially similar text normalization and loaded-card matching. The intended follow-up is to consolidate that shared matching/normalization behavior into one reusable implementation, then have both screens call it while retaining their own independent inputs, query state, screen-specific styling, and result presentation. This is a planned unification, not a description of the current code. Until that work is implemented and verified, keep both current call paths accurately documented and do not introduce a dependency from Collection Detail onto Browse's Fragment methods.


#### About section — Book, Author, and Song

The About section is one shared presentation component in `CollectionDetailFragment`, backed by the matching portrait and landscape views in `fragment_collection_detail.xml`. All three catalog kinds use the same renderer; only the source metadata keys and the date label differ.

**Metadata mapping**

| Item kind | Date source | Date label | Description source |
|---|---|---|---|
| Book | `meta.rd` | Release date | `meta.des` |
| Author | `meta.bd` | Birth date | `meta.des` |
| Song | `meta.rd` | Release date | `meta.des` |

- Read Book and Author values from their `meta` maps. Song values are read from the typed `MediaMeta` model; keep `meta.rd` represented by its dedicated `rd` property.
- Do not substitute legacy or similarly named fields such as Song `meta.rls` for the specified `meta.rd` contract.
- Each value is independent: show the date row when its mapped date is non-blank, and show the Description row when `meta.des` is non-blank. Hide an individual row when its value is absent.
- Show the complete About section when at least one supported field (date or description) has content. Hide it when both are empty. This rule is identical for Book, Author, and Song.

**Genre — explicitly deferred**

- `meta.gnr` is the reserved genre metadata key for Book, Author, and Song.
- Genre display and genre-name resolution are not part of the current implementation. Keep the genre row hidden and do not let genre data affect About-section visibility.
- This is a known incomplete item for a later change: resolve the `meta.gnr` IDs to displayable localized genre names, then enable the existing genre row. Do not silently use the Song-only `meta.genres` list as a substitute for the agreed cross-item `meta.gnr` contract.

**Rendering and formatting engine**

- `bindAbout(...)` is the single rendering entry point for all three item kinds. Keep metadata selection in the relevant Book/Author/Song loading path; do not duplicate About rendering in each loader.
- Format the date with the existing `formatDisplayDate(value, currentLocale())` utility. The Author passes the Birth date label; Book and Song use Release date.
- Normalize Description line endings from CRLF/CR to LF and trim leading/trailing whitespace. Preserve embedded newlines in the TextView; do not flatten paragraphs into one line.
- Bind the same formatted values, labels, and row visibility to portrait and landscape. Rotation must not produce different About content.
- Keep this section below the preceding optional detail sections in both orientations. Do not change the existing section order or unrelated header/action-row behavior when extending About.

#### Final content section — advertisement carousel

- In both portrait and landscape Collection Detail layouts, the advertisement carousel is the final content block: place it after the complete About section, below all other detail sections. It must remain the last item in each orientation's scroll content.
- Reuse the shared `AdvertiseCarouselView` and the `home_advertise` section from `HomeViewModel`; do not create a Collection Detail-specific carousel, adapter, advertisement data source, or mapping.
- The portrait XML places `detailAdvertiseCarousel` at the end of the portrait `NestedScrollView`; the landscape XML places `detailAdvertiseCarouselLand` at the end of the right-column `NestedScrollView`. Both are instances of the same reusable `AdvertiseCarouselView`, both use the same `home_advertise` data and callbacks, and both start with visibility `gone`; the reusable view controls visibility based on whether usable advertisement cards exist.
- Only the carousel in the active orientation is visible/attached. Preserve the final-section placement in both orientations.
- The carousel is the final Collection Detail content section, not part of About, the Action Row, or the related Books/Songs lists. Keep its existing click-to-play and separate Buy behavior as specified in the shared Advertisement carousel widget policy below.

### 8.2 Advertisement carousel widget

The Android app has a reusable native advertisement carousel, implemented by:

- `android/app-mobile/src/main/java/ir/scorika/app/ui/home/AdvertiseCarouselView.kt`
- `android/app-mobile/src/main/java/ir/scorika/app/ui/home/AdvertisePagerAdapter.kt`
- `android/app-mobile/src/main/res/layout/item_advertise_page.xml`

Its data is mapped in `HomeModels.kt` by `HomeData.toUi()` / `advertiseSection()`. It uses the server-provided `advertisements` collection. Each advertisement is mapped to a wide image card: `tmb` supplies the image, `vdo` supplies the video opened when the card itself is tapped, and the first seller entry's `url` supplies the optional purchase destination. Preserve the received advertisement order; do not sort or synthesize advertisements in the client.

#### Current display locations

1. **Home screen (portrait):** the advertisement section is inserted immediately after the `home_book` section. If that section is absent, it is appended after the other mapped sections. It has no header or See All action. The Home screen's landscape presentation uses the separate piano/shortcuts layout and does not display the vertical sections list, so this carousel is not currently shown there.
2. **Collection detail screen (portrait and landscape):** `CollectionDetailFragment` obtains the same `home_advertise` section from the shared Home data and displays it through `detailAdvertiseCarousel` (portrait) or `detailAdvertiseCarouselLand` (landscape) in `fragment_collection_detail.xml`. Both use the same reusable widget, data, and callbacks; this is not a separate advertisement implementation.

Do not describe this as a Library section. The Library list is built from its own selected content sections; do not add the advertisement carousel to Library or route its purchase action through Library's generic card callbacks.

#### Widget behavior and interactions

- The carousel is a native `ViewPager2` inside `AdvertiseCarouselView`, with a page indicator shown only when there is more than one advertisement.
- It advances automatically every 5 seconds while attached, visible, and containing multiple pages. Auto-advance is stopped when detached/hidden or when there are not multiple pages. Preserve this lifecycle behavior when changing the widget.
- The image/card tap opens `AdvertisePlayerActivity`, passing the card's `videoUrl` and optional `purchaseUrl`. Keep the existing player flow and its extras intact.
- A separate Buy shortcut is overlaid at the bottom-right of each page, inset 12dp from the physical right and bottom edges. It is shown only when that advertisement has a non-blank purchase URL. Its click opens that URL with Android's normal `ACTION_VIEW` handler; it must not trigger the card/player click.
- The Buy shortcut uses the shared `@string/Buy` resource from Core and the existing `@drawable/bg_collection_buy` green circular background. Keep its centered white label, 48dp circular size, and physical-right placement (right/right margin, not end/end margin) consistent with the Book detail Buy shortcut. Do not hardcode translated text or create a second drawable/string for this widget.
- The button is part of the advertisement page layout; keep its visibility tied to the current card's usable purchase URL. Recycled pages must not retain stale click targets or visibility from a previous card.
- Keep the carousel's own card click and Buy click as separate callbacks. Do not change the existing card click to open the purchase URL, and do not make Buy open the video player.
- Keep the widget in `:app-mobile`. It is presentation and navigation UI; do not move Android Views, Fragments, Activities, or Android resource dependencies into `:core`.

#### Change-safety rules

Before modifying this widget, inspect the current implementations and callers in `HomeFragment.kt`, `CollectionDetailFragment.kt`, `HomeModels.kt`, `AdvertiseCarouselView.kt`, `AdvertisePagerAdapter.kt`, `SectionAdapter.kt`, and the corresponding XML layouts. Verify both placements and the distinction between card tap and Buy tap.

- Preserve both Home and Collection detail placements unless the product owner explicitly requests a placement change.
- Preserve the Home screen's current portrait/landscape behavior; do not force the Home vertical list into landscape merely to expose the carousel. Collection Detail must show its final carousel in both its portrait and landscape scroll containers.
- Do not add Buy behavior to Library as a side effect of shared adapter signatures. If a generic adapter requires an `onCardBuy` callback for compilation, the Library caller must keep its existing no-op callback unless a separate Library purchase feature is explicitly approved.
- Reuse the Core localized `Buy` string and existing green circular drawable. Never introduce hardcoded English text, a default Material button style, or a new visual treatment for the advertisement Buy shortcut.
- Anchor the overlay to the physical right edge so changing app language/RTL direction does not move it to the left.
- Any change to advertisement JSON fields, seller selection, order, or URL meaning requires checking the current PHP API implementation and Web App policy first. Do not infer a new server contract from the Android mapping alone.
- When changing this section's behavior or presentation, update this policy in the same change and state clearly which of the two placements is affected.


#### Full-screen advertisement video player

Tapping an advertisement card opens `AdvertisePlayerActivity` as a dedicated immersive landscape Activity. Its manifest orientation remains landscape; the Activity hides system bars and returns to the originating screen when Back is tapped or the Activity is closed.

- The player uses Media3/ExoPlayer with the native `PlayerView`, but its default controller is disabled. Do not expose the standard Media3 transport controls or seek bar.
- The player surface fills the landscape screen. A persistent Back icon remains at the upper-left, using the same `ic_back_chevron` visual as the landscape MusicXML player header; it finishes only the advertisement Activity and returns to the screen that launched it.
- When a usable seller URL exists, show the same 48dp green circular localized Buy action at the physical bottom-right (12dp from right and bottom), using `@drawable/bg_collection_buy` and Core's `@string/Buy`. It opens the external URL and must not toggle playback.
- The only transport affordance is a centered Play/Pause control displayed in response to a tap on the video. The control is a 72dp white circle with a centered dark play/pause icon, following the visual language of Hamrahang's circular white playback button. It reflects the current state; while playing it auto-hides after a short interval, and while paused it remains visible so playback can be resumed. Do not show the normal Media3 controller.
- Show the playback timer at the physical bottom-left, inset 12dp from the left and 14dp from the bottom. Reuse Hamrahang `VideoDetailFragment`'s timer presentation: `ic_time` drawable at the start, 6dp drawable gap, `#CCFFFFFF` text/icon tint, 13sp text, and LTR time ordering. Reuse its `formatPlaybackTime` logic and `position/duration` display (not remaining time); include hours for durations of at least one hour. The Buy action remains fixed at the physical bottom-right. Show the independent 3dp horizontal progress strip along the bottom edge at all times. Preserve the existing strip's red progress tint (`#FF0000`) and translucent white track tint (`#66FFFFFF`); update it from the advertisement ExoPlayer's current position and duration.
- Support horizontal drag seeking directly on the video surface, sampled from Hamrahang's `VideoDetailFragment.handleSeekTouch`: the drag starts from the current playback position, and the horizontal displacement maps to a 60-second seek range across the full player width. Clamp the target to the media duration and call ExoPlayer `seekTo` when the drag ends. While dragging, show the target playback time in a large, bold label centered over the video; hide that preview on release or cancellation. A tap without a horizontal drag must continue to toggle Play/Pause. Do not add the default Media3 controller or seek bar.
- The progress strip is now exclusive to the advertisement video player. Remove it from the MainActivity app shell above bottom navigation; do not keep a second copy or tie this strip to music/score playback.
- Keep the Home and Collection Detail advertisement card launchers and their existing `EXTRA_VIDEO_URL` / `EXTRA_BUY_URL` contract unchanged. Do not alter carousel ordering, card click behavior, or the separate Buy-on-card action.

## 9. Security, networking, and lifecycle

- Use the existing Android network stack and current base-URL configuration. Do not create a second Retrofit/OkHttp stack without a concrete requirement.
- Keep credentials and session tokens in the existing secure/session mechanism. Never log passwords, tokens, authorization headers, or private account data.
- Validate and bound remote data before parsing or storing it. MusicXML and MXL are untrusted input; preserve the parser's secure XML settings and archive handling.
- Handle cancellation and lifecycle transitions so a stale request cannot replace a newer screen or score.
- Do not let a failed optional resource (such as an instrument sample or artwork) block core score access.
- Do not introduce periodic network polling or duplicate requests without a verified requirement.

## 10. Build and validation

Run commands from `android/` on Windows:

For a mobile-only change:

```powershell
.\gradlew :app-mobile:assembleDebug
```

For Core changes, run the Core unit tests and build the consuming mobile application:

```powershell
.\gradlew :core:testDebugUnitTest
.\gradlew :app-mobile:assembleDebug
```

Validation must match the change:

- Parser changes: valid/invalid MusicXML, malformed XML, MXL archives, and unsupported constructs.
- Score-model/layout changes: rational timing, pitch alterations, stable element identity, and deterministic layout.
- Editing changes: add/delete/update, composite commands, undo/redo, and revision behavior.
- Playback changes: event ordering, tempo/timing, measure start, track routing, mute/solo, instrument override, and backend adapter behavior.
- API changes: compare actual PHP JSON with Android DTOs/mappers and the Web caller; include authentication and pagination cases where relevant.
- Persistence changes: migration tests and preservation of existing user data.
- UI changes: portrait/landscape, different screen sizes, touch interaction, lifecycle recreation, and preservation of score/playback state.
- MusicXML player/Track Bar changes: verify the first block has no number and the 5th/10th/15th blocks show the expected sequence; toggle **Measure numbers in track bar** both ways and confirm only labels change; verify active-measure highlighting, block seeking, and horizontal timeline following still work, including during repeat playback.

Do not report a build, test, emulator run, or device validation as successful unless it was actually executed and its result inspected. If local toolchain/dependencies prevent a test, state that limitation explicitly.

## 11. Keeping this policy current

When an approved change affects Android architecture or shared behavior:

1. Reopen the implementation files and confirm the behavior.
2. Update this policy and, where relevant, `docs/ANDROID_MUSIC_CORE.md` or `docs/WEB_APP_POLICY.md`.
3. Keep the PHP API, Web client, Android DTOs, and database schema aligned for shared contract changes.
4. Record incomplete capabilities as incomplete; do not convert a planned feature into a verified implementation claim.

### Android score engraving parity update

The native score renderer remains a Kotlin/Canvas implementation; VexFlow 5.11.0 is its engraving reference, not an Android runtime dependency. Beam grouping, filled beam geometry, stem-to-beam joins, supported MusicXML beam levels/hooks, and final content-height calculation are documented in [ANDROID_SCORE_ENGRAVING.md](ANDROID_SCORE_ENGRAVING.md). The Kotlin implementation is intentionally not claimed to be a complete port of VexFlow's beam optimizer; preserve that limitation in future documentation and reviews.
