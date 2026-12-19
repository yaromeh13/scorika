# Android Score Engraving & Scale Guidelines

> **Scope:** Native Android score rendering in `:app-mobile`, with shared geometry and notation rules in `:core`.
> **Status:** Reference baseline for the current incremental Canvas renderer. Re-check the implementation and VexFlow version before changing these values.

This document records the coordinate system and the engraving reference used for the Android score so that future changes do not gradually drift in scale or placement.

## 1. Rendering architecture

- Android score display is native: `NotationLayout` produces platform-independent layout data and `ScoreCanvasView` draws it with Android Canvas.
- Do not use a WebView, browser SVG, a screenshot, or the Web App's VexFlow runtime as the Android rendering implementation.
- VexFlow is a visual/behavioral reference for engraving measurements. It is not a runtime dependency of the Android renderer.
- Keep layout decisions in Core where they are reusable and platform-independent. Keep Android Paint/Canvas operations in the app renderer.
- Keep drawing, hit-testing, selection, and playback identities aligned. A visual change must not change score element IDs, measure order, playback routing, or musical timing.

## 2. Coordinate system and density

The current `ScoreCanvasView` uses layout coordinates that are density-independent:

- `onDraw()` applies one `canvas.scale(density, density)` before drawing the score.
- Staff geometry, note positions, glyph sizes, and spacing values passed to drawing methods are therefore expressed in the renderer's logical units (dp-like units), not raw device pixels.
- `onTouchEvent()` converts touch coordinates back with `event.x / density` and `event.y / density` before calling `NotationLayout.hitTest()`.
- Do not add a second density conversion to individual drawing methods or to Core layout values. Doing so will make the score too large/small on high-density screens and desynchronize hit-testing.
- If the Canvas transform changes, update drawing and touch conversion together.

## 3. Staff geometry — canonical baseline

The current native renderer uses:

| Measurement | Baseline |
|---|---:|
| Staff line count | 5 |
| Staff line spacing | 10 logical units |
| Top-to-bottom staff span | 40 logical units |
| Half-space / diatonic step | 5 logical units |
| Staff line stroke | 0.9 logical units |

The five lines are drawn for indices `0..4` at:

```kotlin
y = staff.top + line * staffLineSpacing
```

with `staffLineSpacing = 10f`.

Consequences:

- The staff's bottom line is `staff.top + 40f`.
- Adjacent line/space positions are 5 units apart.
- Ledger-line and pitch-position calculations must use the same staff origin and half-space interval.
- Do not independently hardcode a different staff spacing in the clef, note, accidental, ledger-line, stem, beam, or hit-test code.
- If the baseline spacing is intentionally changed, update every dependent geometry calculation and validate the full score visually.

This baseline follows the current VexFlow 5.11.0 reference setup used during comparison: 10px between staff lines and a 40px five-line staff span. Android expresses the equivalent renderer geometry in its logical coordinate space.

## 4. Clef size and vertical anchoring

The current clef rendering baseline is:

- Nominal clef font size: `39f`.
- Reference: VexFlow 5.11.0's default clef notation-font size of 39.
- Clef glyphs are drawn from the Bravura SMuFL font bundled with Android.
- The clef's font baseline is anchored to the staff line specified by the clef's `line` value, not to the vertical center of the glyph or the center of the staff.

The current reference-line defaults are:

| Clef | Default line |
|---|---:|
| G (treble) | 2 |
| F (bass) | 4 |
| C (alto/tenor family) | 3 |
| Percussion | 3 |

The current baseline calculation is:

```kotlin
val anchorLine = (clefLine ?: defaultLine).coerceIn(1, 5)
val anchorY = staff.top + (5 - anchorLine) * staffLineSpacing
drawMusicGlyph(canvas, glyph, x, anchorY, 39f)
```

Here, line 1 is the bottom staff line and line 5 is the top staff line in the MusicXML clef-line convention used by the renderer. The formula maps that line number to the Canvas Y coordinate.

Important distinction:

- Matching VexFlow's nominal 39 size and reference-line baseline is the scale/placement contract.
- It does **not** guarantee pixel-identical glyph outlines. Android uses the bundled Bravura font and Android Paint font metrics; VexFlow's glyph metrics and rendering pipeline may differ.
- If the clef looks optically too high/low or too large/small, first inspect the font asset, glyph mapping, baseline, and Canvas density transform. Do not casually change staff spacing or the anchor formula to compensate for a font-metric issue.
- Preserve the actual MusicXML clef line for clef changes. The default line is only a fallback when the source does not provide one.

## 5. Time-signature engraving

The reference is the exact VexFlow runtime bundled at `webapp/js/vexflow.js` (the project's 5.11.0 build), not a generic SMuFL size assumption.

The bundled implementation establishes these rules for numeric time signatures:

- The global default notation/text font size is `30px`, and the default music-font family begins with Bravura.
- `TimeSignature` sets `topLine = 1` and `bottomLine = 3`. These are zero-based stave line indices: the second and fourth staff lines.
- The numerator and denominator are rendered as complete Bravura text runs. VexFlow measures each run, uses the wider run as the shared width, and centers the shorter run horizontally.
- The modifier's default horizontal padding is `15px` on each side.
- The text is drawn at the calculated text baselines returned by the stave line geometry. It is not vertically centered by its ink bounds.

Android follows those same rules:

- Use `timeSignatureGlyphSize = 30f`, matching the bundled VexFlow default text size in the shared logical coordinate system.
- Measure each complete Bravura digit string with `Paint.measureText`. Do not add artificial inter-digit gaps; let the font's own advances/kerning determine the run width.
- Center numerator and denominator within the wider measured run, with `15f` horizontal padding on each side.
- Draw the numerator at `staff.top + staffLineSpacing` and denominator at `staff.top + staffLineSpacing * 3`. These are baselines corresponding to VexFlow stave lines 1 and 3, not optical center coordinates.
- Core cannot measure the Android font directly, so its prefix reservation uses a conservative estimate of `18f` per digit plus `30f` total horizontal padding. Android drawing still uses the actual Bravura run widths.
- Render a time signature only at the beginning of a score or when the value changes, matching the Web App's attribute-change behavior.
- The current model represents numeric meters as `beats/beatType`. Common time (`C`) and cut time (`C|`) are not represented by the current Android `TimeSignature` model and must not be silently inferred.

When adjusting this element, compare the actual numerator and denominator ink bounds, shared horizontal centering, 15-unit side clearances, the gap after the key signature, and the gap before the first note. Check one-digit and multi-digit meters (for example `3/4`, `12/8`) and a meter change in a later measure.

## 6. SMuFL font and glyph handling

- The native renderer loads `scorika/fonts/Bravura.otf` and resolves glyph names through the bundled `scorika/music-fonts/bravura/glyphnames.json`.
- Prefer named SMuFL glyphs over hand-drawn approximations when a supported glyph exists.
- Keep glyph-name-to-codepoint lookup centralized. Do not scatter hardcoded Unicode values across drawing methods.
- Use the existing centered-glyph helper for glyphs whose visual center must align with a layout point. Use the baseline helper when the engraving rule is baseline-based (notably clefs).
- Restore modified Paint properties after drawing so a glyph's size, alignment, or typeface cannot leak into subsequent elements.
- A font fallback is a resilience path, not proof that the correct music glyph was rendered. Missing glyphs should remain detectable during development.

## 7. Notes, ledger lines, stems, beams, and signatures

- Derive note vertical placement from pitch plus the active clef sign and clef line. A clef change affects notes after its musical position; do not assume treble clef for every staff.
- Use the 5-unit half-space interval for diatonic note steps while the 10-unit line spacing remains canonical.
- Ledger lines must be aligned to the same staff-line grid and extend only as far as required by the note position.
- Keep notehead glyph scale, stem geometry, beam geometry, and hit-test bounds coordinated. Do not tune one in isolation if it causes visual or interaction drift.
- Key-signature accidental positions must be based on the active clef and its line. Preserve the established sharp/flat order and avoid placing symbols over the clef or time signature.
- Time-signature glyphs and other centered symbols should use measured glyph-run widths for horizontal placement rather than assuming every digit has the same width.
- Measure prefix reservations (clef, key signature, time signature) must agree with the drawing positions so the first note cannot overlap them.

The current implementation uses a 36-unit music-font em for SMuFL noteheads, which yields an approximately 9-unit notehead height for glyphs designed around one quarter of the em. Treat this as a current renderer choice, not a universal SMuFL rule; inspect actual glyph bounds before changing it.

## 8. Visual reference versus exact equivalence

Use the repository's Web App VexFlow 5.11.0 implementation as a reference when checking notation conventions and nominal dimensions. The current comparison baseline includes:

- 10px staff-line spacing;
- 40px five-line staff span;
- 39px default clef notation-font size;
- clef placement on the configured reference staff line.

Do not claim that the Android renderer is feature-equivalent to VexFlow. It is an incremental native engraving engine. Font metrics, glyph outlines, spacing algorithms, and supported notation may differ.

When investigating a mismatch:

1. Confirm the active clef sign and source clef line.
2. Confirm the staff top and the shared 10-unit line spacing.
3. Confirm that density is applied exactly once.
4. Confirm the Bravura glyph name/codepoint and font asset.
5. Compare the glyph's actual bounds and baseline before changing its nominal size.
6. Check the same score at more than one display density and with more than one clef.

## 9. Change and validation checklist

Before changing engraving scale or placement:

- [ ] Read this document and the current `ScoreCanvasView.kt` and `NotationLayout.kt`.
- [ ] Check the actual VexFlow version and the relevant reference behavior; do not rely on remembered values from another version.
- [ ] Identify every calculation that depends on staff spacing or staff origin.
- [ ] Keep Canvas drawing coordinates and touch hit-testing in the same logical coordinate space.
- [ ] Verify treble, bass, C-clef, percussion, and a non-default MusicXML clef line.
- [ ] Verify notes on staff lines/spaces and ledger lines above and below the staff.
- [ ] Verify key/time signatures, clef changes, measure starts, stems, and beams.
- [ ] Check portrait/landscape and at least two screen densities.
- [ ] Ensure score selection and playback behavior are unchanged.
- [ ] Add or update tests for geometry calculations where practical; visual inspection alone does not validate parser or playback behavior.

## 10. Current implementation pointers

- Native renderer: `android/app-mobile/src/main/java/ir/scorika/app/notation/ScoreCanvasView.kt`
- Shared notation layout: `android/core/src/main/java/ir/scorika/core/music/layout/NotationLayout.kt`
- Web reference renderer: `webapp/js/vexflow.js`
- Bundled Bravura font: `android/app-mobile/src/main/assets/scorika/fonts/Bravura.otf`
- SMuFL glyph-name map: `android/app-mobile/src/main/assets/scorika/music-fonts/bravura/glyphnames.json`
