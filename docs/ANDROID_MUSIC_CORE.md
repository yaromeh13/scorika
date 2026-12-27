# Scorika Android Music Core

> **Status:** Current implementation and support boundaries for the Android music core.  
> **Scope:** `android/core/` plus the Android-native score/player integration in `:app-mobile`.  
> **Validation note:** The incomplete-measure/pickup tests were reported passing by the project owner after the latest implementation. Other behavior is described from the current source; do not infer that every edge case has exhaustive device-level validation.

This document records what is implemented today, how the Android score pipeline is connected, and which MusicXML/engraving behaviors remain incomplete. It is not a claim of full MusicXML or professional engraving compatibility.

## 1. Architecture and rendering boundaries

- Android remains a primarily native application. The score is parsed and modeled in Kotlin, laid out by the shared Core module, and drawn by the native Android Canvas view.
- `:core` owns reusable score models, MusicXML parsing, playback planning, notation layout, editing commands, and platform-neutral workspace/repository contracts.
- `:app-mobile` owns Android Views, Fragments, transport UI, scrolling, touch handling, and integration with the Android audio backend.
- Android does **not** use a full-screen WebView and does not execute VexFlow or OSMD to render its score.
- VexFlow 5.11 is an engraving reference for notation behavior and geometry. OSMD sources under `o/` are a reference for MusicXML interpretation and measure semantics. Neither JavaScript library is an Android runtime dependency.
- The Web App remains independent: it uses its own VexFlow/browser rendering and Web Audio implementation. Android changes must not silently change the Web App's SVG interaction or audio behavior.
- The Android score is intentionally one continuous horizontal score. The user navigates it through horizontal scrolling; automatic page/system wrapping is not part of the current design.

## 2. MusicXML and score model

### Implemented import and model capabilities

- Exact rational musical time and fractional pitch alterations.
- MusicXML `score-partwise` parsing with secure XML configuration: external entities, external DTD loading, and external schema access are disabled where supported by the platform XML provider.
- The original source XML is retained with the parsed score.
- Plain MusicXML and compressed MXL import. MXL archive entries are read in memory; archive paths are not extracted to the filesystem.
- Score structure for parts, staves, voices, measures, notes, rests, pitches, clefs, key/time signatures, source instruments, tempo marks, and repeat marks.
- Note stem direction, beam levels, notehead metadata, articulations, ornaments, barline location/style/repeat/ending metadata, metronome tempo marks, and dynamic marks are parsed into the score model.
- Backup/forward cursor handling, chord positioning, staff/voice assignment, and fractional musical positions are represented by the parser/model.
- The parser retains source information for constructs that are not yet interpreted or rendered. A parsed metadata field is not proof of complete engraving or playback support.

### Incomplete measures, pickup, and anacrusis

The model distinguishes the actual written measure length from the nominal length implied by the active time signature:

- `Measure.duration` is the **actual** duration calculated from the musical content in the measure.
- `Measure.nominalDuration` stores the nominal measure length derived from the active time signature, when available.
- `Measure.isImplicit` records an explicit MusicXML `implicit="yes"` declaration or a measure inferred to be shorter than its nominal time-signature length.
- The parser no longer pads a short measure to a full time-signature length merely because the XML omitted `implicit="yes"`.
- Absolute start positions of subsequent measures advance by the actual duration. Consequently, a pickup at the beginning and a short/incomplete measure later in the piece do not introduce artificial silence into the playback timeline.
- Playback planning and notation layout consume the actual `duration`; nominal duration remains separate metadata for interpretation and display decisions.

The current inference is intentionally straightforward: when an active time signature is known and the measure's actual content is shorter, it is marked implicit. This is not a complete implementation of every MusicXML convention for implicit measures, irregular bars, polymeter, or cross-part discrepancies. Measures with no known time signature retain a null nominal duration.

### Parser boundaries

- The current importer supports MusicXML `score-partwise`; `score-timewise` is not implemented.
- Grace notes, unpitched notes, and unsupported notation constructs are not to be silently converted into ordinary pitched notes.
- Ties, tuplets, lyrics, ornaments, and other constructs may have partial metadata support without complete visual or playback behavior. Check the current parser, renderer, and tests independently before claiming full support.
- MusicXML ending markers are retained as metadata. The current repeat traversal described below handles forward/backward repeat markers; it does not yet claim complete first/second-ending playback semantics.

## 3. Playback planning and tracks

### Playback plan

The Core playback planner builds a platform-neutral plan containing:

- Planned notes with source note identity, playback track, absolute quarter-note position, duration, pitch, and velocity metadata.
- Note On and Note Off events.
- Tempo changes mapped onto the expanded playback timeline.
- Playback-bar entries with source measure identity/index, measure number, timeline start, and actual duration.
- Diagnostics for ambiguous track routing.

Events are sorted by musical position. At an identical position, Note Off events precede Note On events, followed by deterministic note-ID ordering.

### Repeat traversal

- Forward repeat markers establish a repeat start; backward repeat markers trigger traversal back to that point.
- The backward marker's `times` value is honored when present and positive; otherwise the default is two total passes.
- A safety ceiling prevents unbounded expansion of the playback measure sequence.
- Each repeated occurrence receives a new continuous timeline position while retaining the identity/index of its source measure.
- Tempo changes and note events are expanded into the corresponding repeated timeline occurrences.
- The resulting `playableBars` list is shared with the track-bar UI and notation playhead mapping.

This is the currently implemented repeat subset. Complex nested repeats, multiple repeat regions, and ending/jump navigation must not be assumed complete solely because repeat metadata is parsed.

### Track routing and instrument selection

- The default router creates one independent playback track per MusicXML staff.
- A multi-staff piano part therefore receives independent staff tracks, allowing upper/lower staff control separately.
- A track may use a user-selected instrument override. The override takes precedence over source instrument metadata and applies only to its own track.
- Track settings are retained in the plan. Mute/Solo are live playback controls and do not remove tracks from the plan or track-bar presentation.
- Notes that match more than one explicit playback track are diagnosed as ambiguous rather than scheduled twice.
- MIDI 2.0 UMP packet representation and Channel Voice Note On/Off encoding exist in Core. This does not mean the UMP representation is directly connected to the Android FluidSynth backend; that requires an explicit adapter and capability/loss handling.

## 4. Android player and transport integration

The native score/player screen integrates the Core plan with a shared transport controller and Android UI.

### Transport operations and controls

The Android player currently exposes or integrates the following transport capabilities:

- Play, Pause, Resume, Stop, and Seek.
- Tempo selection; the current UI slider range is 10–320 BPM and its initial UI value is 120 BPM. A loaded score may supply its own tempo.
- Loop playback using a measure/bar range.
- Sustain control.
- Playback progress/time display.
- Track-level instrument, mute, and solo controls.
- Measure/bar navigation through the track-bar presentation and measure overlay.
- Seeking to a selected note in the score.

Transport timing is based on musical position and the playback controller's clock. UI refresh intervals are for publishing/displaying state, not the authoritative source of musical time.

### Score-scoped Sustain pedal

- The MusicXML player exposes a Sustain toggle for the active score session. It sends MIDI Control Change 64 (CC64) through the Android FluidSynth adapter; it is not Reverb or Chorus.
- The default state is OFF for each newly opened score. The state is transient and is not persisted as a global audio preference.
- The UI toggle is shown in the landscape navigation rail immediately before FluidSynth settings, and is hidden in portrait. OFF is visually dimmed; ON is shown at full opacity.
- The controller applies CC64 to the FluidSynth MIDI channels used by score playback. Turning it off sends CC64 value 0; turning it on sends value 127.
- On player teardown, the pedal is released and the next score starts with Sustain OFF.
- Pause and Seek temporarily release the pedal to silence held notes, then restore the selected state for continued playback. This must not visually toggle the user's setting.
- A failed backend command must not be reflected as a successful UI state change.
- The project owner has reported successful testing of the Sustain toggle, including the current implementation. This is owner-reported validation; no independent build/device test was run as part of this documentation update.

### Seek by tapping a note

- The native Canvas view hit-tests score elements.
- Tapping a note invokes the note-seek callback with that note's exact musical start position.
- The player seeks the transport to that position and resumes/continues according to the controller's existing play-state behavior.
- A rest or empty area is not treated as a note seek target.
- A note tap re-enables playback-follow mode so the score can move to the newly selected position.

### Playback cursor and automatic horizontal following

- The Canvas renderer draws a vertical playback cursor at the current transport position.
- The cursor is mapped through the score's notation layout, including variable measure widths and event offsets.
- The player automatically scrolls the horizontal score when the cursor moves outside its safe visible region.
- A deliberate manual touch/drag of the score takes control from automatic following.
- Starting playback or seeking by tapping a note re-enables following.
- Backward cursor movement is detected so the view can follow a jump to an earlier source measure during repeat playback.

### Repeat-aware cursor mapping

The playback timeline may contain multiple occurrences of the same source measure. The Canvas therefore uses the expanded `playableBars` timeline to map a transport quarter position to the correct source-measure engraving location. This is necessary for the cursor and auto-scroll to return to the original visual measure when a repeat sends playback backward.

### Measure overlay and track-bar view

- The player provides a measure overlay that can seek to the selected playable bar.
- The overlay remains present and interactive even when the optional measure divider lines are hidden. The `showMeasureLines` setting controls only the visual lines; it must not disable measure selection or seeking.
- The track-bar view is built from planned tracks and expanded playable bars.
- Track-bar measure blocks seek to the corresponding playback-bar start position.
- Track-bar blocks display a sequence number on every fifth block: the first block is unnumbered, followed by 5, 10, 15, 20, and so on. The count follows the ordered `playableBars` list, so repeated playback occurrences are counted as separate timeline blocks.
- The number labels are independently controlled by the **Measure numbers in track bar** option, located immediately after **Show measure lines** in the instrument/options sheet. The preference is stored in `SynthAudioPreferences`, defaults to enabled for a fresh installation, and can be changed without rebuilding the track-bar content.
- Turning the option off hides only the numeric labels; measure blocks, active-measure highlighting, seeking, and scrolling remain available. The setting is observed while the player is active and is applied when track-bar content is loaded.
- When playback enters a different measure, the track timeline scrolls horizontally as needed to keep the active block within a safe visible region. The fixed track-information column does not move. This is measure-follow behavior, not pixel-for-pixel mirroring of the score Canvas scroll position.
- Track selection and track-level mute/solo actions are routed to the playback controller.
- The score view and track-bar view are alternate presentations of the same playback plan; changing presentation must not change measure order, playback routing, or transport state.

## 5. Native notation layout and Canvas engraving

### Layout

- The Core layout is platform-neutral and horizontally linear.
- Measure widths are based on actual rhythmic duration and event density, with a minimum readable measure width.
- Layout reserves space for clefs, key/time signatures, accidentals, noteheads, ledger lines, stems, beams, and barlines.
- Event offsets are retained so note hit-testing and playback-cursor positioning use the same engraving geometry.
- Active clef changes and clef line information are considered when placing notes.
- Incomplete measures use their actual duration for rhythmic layout. A minimum width still applies to preserve readable engraving; a short measure is not necessarily rendered at a strict proportional fraction of a full measure.

### Current Canvas engraving

The native Canvas renderer currently includes:

- Five-line staffs and continuous horizontal measure layout.
- Measure numbers.
- Treble, bass, and C clefs.
- Key and time signatures.
- Common single, double, final, dashed, and dotted barlines.
- Repeat dots.
- Duration-sensitive note and rest heads.
- Explicit accidentals and ledger lines.
- Stems, flags, dots, and basic beam groups.
- Dynamic marks, common articulations, and shorthand ornament labels.
- Playback cursor drawing and note hit-testing/selection.
- Repeat-aware mapping from the expanded playback timeline back to the source score.

The renderer is incremental, not a complete MusicXML engraving engine. Do not describe it as feature-equivalent to VexFlow or OSMD.

### Engraving reference policy

- Use VexFlow as a reference for engraving rules, spacing, beam geometry, and notation presentation.
- Use OSMD in `o/` as a reference for MusicXML interpretation and measure behavior where useful.
- Port the required behavior into the Kotlin score model/layout/Canvas implementation with tests.
- Do not add a runtime dependency on the JavaScript bundles, WebView, browser DOM, or SVG renderer.

## 6. Editing and workspace foundations

- Command-based score editing supports pitch/duration changes, add/delete operations, composite commands, undo, redo, and revision numbers.
- Platform-neutral project/workspace models and repository contracts exist.
- Durable Room/IndexedDB project serialization and complete cross-platform persistence are separate concerns; do not infer their completion from the presence of the repository interfaces.
- Android MusicXML source caching and Room metadata are documented in the Android application policy; this Core document does not redefine the app's storage contract.

## 7. Audio backend boundary

- Android audio integration uses the app's native audio/backend path; Core playback plans remain backend-neutral.
- The Core MIDI 2.0 UMP representation is not automatically a FluidSynth adapter.
- Backend-specific instrument loading, sample availability, scheduling, and lifecycle behavior must be validated in the app module.
- The app-level FluidSynth adapter exposes Sustain through native `fluid_synth_cc` using MIDI CC64. The Core audio-engine contract remains backend-neutral; implementations that do not support Sustain report failure.
- Sustain is a score-session control, not a persisted global audio effect. The app controller applies it to the score playback channels and releases it during player teardown and transport note cleanup.
- Missing MusicXML velocity remains null in the plan; the backend must apply a documented default policy.
- Do not claim every MIDI instrument or every SoundFont is available merely because a program number or instrument metadata is parsed.

## 8. Validation status and test coverage

The Core test suite includes parser, model, playback, and layout coverage. The project owner has reported that the latest incomplete-measure tests passed.

The new incomplete-measure test covers a score containing:
- A one-quarter-note pickup measure explicitly marked `implicit="yes"` in 4/4.
- A following full four-quarter-note measure.
- A later two-quarter-note measure without the XML `implicit` attribute.
- Actual measure start positions and playback-bar durations based on those real lengths.
- Shorter layout width for the incomplete measures compared with the full measure.

For Core changes, run from the `android/` directory:

```powershell
.\gradlew :core:testDebugUnitTest
.\gradlew :app-mobile:assembleDebug
```

Validation must remain separated by layer:

- **Parser:** malformed/valid MusicXML, MXL archives, multiple parts/staves/voices, backup/forward, chords, ties, implicit/incomplete measures, and unsupported constructs.
- **Playback planner:** actual measure durations, event ordering, repeat expansion, tempo mapping, track routing, mute/solo settings, and ambiguous routes.
- **Layout/Canvas:** rational positions, minimum measure width, note spacing, active clefs, hit testing, cursor mapping, and repeat occurrences.
- **Player UI:** note seek, manual scroll vs follow mode, seek/loop/stop behavior, measure overlay visibility, track-bar navigation, and lifecycle changes.
- **Audio backend:** instrument resolution, missing sample handling, note release, timing, and backend adapter behavior.

Do not report a build, test, emulator run, or device validation as successful unless it was actually executed and its result inspected. The latest pickup/incomplete-measure test success in this document is based on the project owner's report, not an independently run CI job.

## 9. Known limitations and next work

The following are not to be represented as completed without further implementation and tests:

1. Full MusicXML coverage, including `score-timewise`, grace notes, unpitched notes, complex tuplets, lyrics, and uncommon notation.
2. Complete engraving for chord collisions, ties/slurs, complex beam groups, tuplets, lyrics, and all articulations/ornaments.
3. Full repeat semantics, including nested/multiple repeat structures, first/second endings, and other navigation directives.
4. A complete tempo map/sequencer/backend adapter with documented handling of tempo transitions, velocity defaults, and backend limitations.
5. A verified MIDI 2.0 UMP-to-FluidSynth adapter.
6. Complete project persistence/serialization and cross-platform workspace synchronization.
7. Full score editing UI and durable save/export behavior.
8. Exhaustive multi-part alignment and diagnostics for different measure durations across parts/staves.

## 10. Maintenance rules

- Update this document whenever shared score models, parsing, playback planning, notation layout, engraving, or editing behavior changes.
- Update `docs/ANDROID_GLOBAL_POLICY.md` when the Android player UI, navigation, lifecycle, audio integration, or user-facing behavior changes.
- Keep Web App behavior documented independently in `docs/WEB_APP_POLICY.md`.
- Keep implementation facts, product decisions, and incomplete work clearly separated.
- Re-open the current Kotlin source and tests before relying on this document for a future code change.
