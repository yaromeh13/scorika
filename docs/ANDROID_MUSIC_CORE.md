# Android Music Core — Initial Implementation

This document records the first implementation slice of the Scorika music architecture.

## Implemented

- Exact rational musical time and fractional pitch alterations.
- A platform-independent score model for parts, staves, voices, measures, notes, rests, pitches, clefs, key/time signatures, source instruments, tempo marks, and repeat marks.
- Secure MusicXML score-partwise parsing. External entities, external DTD loading, and external schema access are disabled where supported by the platform XML provider; the source XML is retained with the parsed score.
- Parsing of note stem direction, beam levels, notehead metadata, articulations and ornaments, barline location/style/repeat/ending metadata, metronome tempo marks, and dynamic marks.
- Plain MusicXML and compressed MXL import. MXL entries are read in memory and archive paths are never extracted to the filesystem.
- Default piano grand-staff routing into independent upper- and lower-staff playback tracks.
- Per-track user instrument override. A user override has priority over source instrument metadata and applies only to its own playback track.
- An initial playback plan with Note On/Off events, mute/solo filtering, and deterministic same-position ordering.
- MIDI 2.0 UMP packet representation and MIDI 2.0 Channel Voice Note On/Off encoding.
- A platform-neutral, horizontally linear notation layout with measure widths derived from rhythmic duration and event density, active-clef-aware note placement, and stable element hit testing.
- Native Canvas engraving for five-line staffs, measure numbering, treble/bass/C clefs, key/time signatures, common single/double/final/dashed/dotted barlines, repeat dots, duration-sensitive note/rest heads, explicit accidentals, ledger lines, stems, flags, dots, basic beam groups, dynamic marks, common articulations, and shorthand ornament labels.
- Command-based score editing with pitch/duration changes, add/delete operations, composite commands, undo, redo, and revision numbers.
- Platform-neutral project/workspace models and a repository contract.

## Deliberate boundaries

- This is an initial importer for MusicXML score-partwise; score-timewise is not yet supported.
- The parser retains the original XML, but does not yet interpret every MusicXML construct. Grace notes, unpitched notes, and unsupported notation must be treated as incomplete capabilities, not silently converted into ordinary pitched notes.
- Repeats are retained as navigation metadata. No repeat count or playback traversal is inferred yet.
- Missing MusicXML velocity remains null; the audio backend must apply a documented default policy.
- MIDI 2.0 UMP encoding is not wired directly to FluidSynth. The current Android FluidSynth integration remains a backend with its own supported MIDI API; an explicit adapter and capability/loss report are still required.
- The Canvas renderer is still an incremental engraving engine, not a complete MusicXML engraving implementation. It intentionally keeps a single continuous horizontal score and does not perform page/system wrapping. It does not replace VexFlow in the Web App.
- The existing web application, VexFlow renderer, responsive/orientation behavior, and clickable SVG instrument remain independent and unchanged.
- The existing Android app shell and circular CPiano widget remain unchanged. The score view is a reusable native component and is not yet connected to a complete score workspace.
- The repository contract is defined, but durable Room/IndexedDB implementations and project serialization are not included in this first slice.

## Validation still required

The Android unit tests have been added but could not be run in this environment because the repository could not be cloned and the Gradle distribution/dependencies are not available offline. Run the core test task locally before relying on this implementation.

## Next implementation work

1. Run the Android unit tests and fix platform/toolchain-specific issues.
2. Add parser coverage for the repository's Old MacDonald MusicXML asset and MXL archives.
3. Add a complete tempo map, sequencer clock, scheduler, and a tested audio backend adapter.
4. Continue notation layout and Canvas engraving for chord collision handling, ties/slurs, dynamics, articulations, ornaments, lyrics, tuplets, complex beam groups, and other unsupported MusicXML notation. Preserve the current continuous horizontal score unless a separate product decision changes it.
5. Connect a score workspace to the existing Android application without replacing its current navigation.
6. Add a Web adapter only where a shared JSON contract is required; do not make the web application depend on Android code.
7. Add project serialization and platform repository implementations.
