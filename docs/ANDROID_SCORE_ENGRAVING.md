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

- VexFlow 5.11.0 stores its default clef size as `30pt` (`fontSize = 30` in the bundled defaults).
- The browser Canvas font string uses point units; `30pt` corresponds to approximately `40 CSS px` at the standard 96-DPI CSS scale.
- Android therefore uses `40f` in its density-scaled logical Canvas coordinate space.
- Clef glyphs are drawn from the bundled Bravura SMuFL font.
- The glyph baseline is anchored to the clef's reference staff line, not to the vertical center of the glyph.

The clef reference-line mapping is equivalent across the two renderers, but the numbering direction differs:

| Clef | VexFlow line (zero-based from top) | Android/MusicXML line (one-based from bottom) |
|---|---:|---:|
| G (treble) | 3 | 2 |
| F (bass) | 1 | 4 |
| C (alto/tenor family) | 2 | 3 |
| Percussion | 2 | 3 |

The current Android baseline calculation is:

```kotlin
val anchorLine = (clefLine ?: defaultLine).coerceIn(1, 5)
val anchorY = staff.top + (5 - anchorLine) * staffLineSpacing
drawMusicGlyph(canvas, glyph, x, anchorY, 40f)
```

Here, Android/MusicXML line 1 is the bottom staff line and line 5 is the top staff line. The calculation maps the source line to the same physical staff line that VexFlow selects with its top-down zero-based index.

Important distinction:

- Match VexFlow's 30pt font size as approximately 40 CSS px in Android; do not mistake the stored point value for a pixel value.
- Matching nominal size and reference-line anchoring does **not** guarantee pixel-identical outlines. Font-file versions, glyph metrics, and Canvas/browser rendering can still differ.
- If the clef looks optically high/low or too large/small, inspect the actual Bravura asset, glyph mapping, measured ink bounds, baseline, and density transform before changing staff geometry.
- Preserve the actual MusicXML clef line for clef changes. The default line is only a fallback when the source does not provide one.

## 5. Time-signature engraving

The reference is the exact VexFlow runtime bundled at `webapp/js/vexflow.js` (the project's 5.11.0 build), not a generic SMuFL size assumption.

The bundled implementation establishes these rules for numeric time signatures:

- The global default music font size is stored as `30pt`, not `30px`. VexFlow's Canvas font string retains point units; at the standard 96-DPI CSS scale this is approximately `40 CSS px`.
- The default music-font family begins with Bravura.
- `TimeSignature` sets `topLine = 1` and `bottomLine = 3`. These are zero-based stave line indices: the second and fourth staff lines.
- The numerator and denominator are rendered as complete Bravura text runs. VexFlow measures each run, uses the wider run as the shared width, and centers the shorter run horizontally.
- The modifier's default horizontal padding is `15px` on each side.
- VexFlow applies a half-line baseline shift when the taller measured text run has an ink height greater than `30px`. This is a glyph-metric condition, not an unconditional shift.
- The text is drawn at the calculated text baselines; it is not vertically centered by its ink bounds.

Android follows those rules in its density-scaled logical coordinate space:

- Use `timeSignatureGlyphSize = 40f`, matching VexFlow's `30pt` as approximately `40 CSS px`; do not copy the numeric point value directly into Android Paint.
- Measure each complete Bravura digit string with `Paint.measureText`. Do not add artificial inter-digit gaps; let the font's own advances/kerning determine the run width.
- Center numerator and denominator within the wider measured run, with `15f` horizontal padding on each side.
- Measure each run's ink bounds. Apply a `0.5` staff-line shift only when the taller run's measured height exceeds `30` logical units, matching VexFlow's conditional `lineShift`.
- Draw the numerator at `staff.top + staffLineSpacing * (1 - lineShift)` and denominator at `staff.top + staffLineSpacing * (3 + lineShift)`. These baselines correspond to VexFlow stave lines 1 and 3, including its conditional shift.
- Core cannot measure the Android font directly, so its prefix reservation uses a conservative estimate of `24f` per digit plus `30f` total horizontal padding. Android drawing still uses the actual Bravura run widths.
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
- Beams are filled polygons drawn with Canvas `Path`, not thin stroked lines. Their thickness is `0.5 × staffLineSpacing` (5 logical units at the current 10-unit staff spacing).
- Multiple beam levels are read from each MusicXML beam mark's `number`. Adjacent marked notes form continuous filled beam segments; `forward hook` and `backward hook` create short secondary beams toward the next or previous note.
- The nominal gap between beam levels is `0.75 × staffLineSpacing` (7.5 logical units). Keep the beam's inner edge aligned with the stem tip so stems meet the filled beam cleanly.
- Beam slope is derived from the outer stem tips and clamped to ±0.25. Preserve the same calculated beam line when positioning stem endpoints and drawing beam polygons.
- Keep beam color synchronized with the participating notes' active/selected state. Do not alter score element IDs, beam grouping by part/measure/staff/voice, or playback data while changing beam appearance.
- Key-signature accidental positions must be based on the active clef and its line. Preserve the established sharp/flat order and avoid placing symbols over the clef or time signature.
- Time-signature glyphs and other centered symbols should use measured glyph-run widths for horizontal placement rather than assuming every digit has the same width.
- Measure prefix reservations (clef, key signature, time signature) must agree with the drawing positions so the first note cannot overlap them.

The current implementation uses a 36-unit music-font em for SMuFL noteheads, which yields an approximately 9-unit notehead height for glyphs designed around one quarter of the em. Treat this as a current renderer choice, not a universal SMuFL rule; inspect actual glyph bounds before changing it.

## 8. Visual reference versus exact equivalence

Use the repository's Web App VexFlow 5.11.0 implementation as a reference when checking notation conventions and nominal dimensions. The current comparison baseline includes:

- 10px staff-line spacing;
- 40px five-line staff span;
- 30pt default clef and music-font size (approximately 40 CSS px);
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


## 11. Beam fitting and final content height (updated)

The Android beam renderer now shares one fitted beam line between stem endpoints and filled polygons:

- The line is fitted against all stem tips using a least-squares slope, then clamped to VexFlow's default range of -0.25 to +0.25. This is closer to VexFlow's group-wide fit than calculating a slope from only the first and last note.
- The group currently uses the first note's resolved stem direction for beam geometry. Mixed-direction groups still need dedicated validation against VexFlow's automatic direction selection.
- Stems start at the measured notehead edge. Up-stems meet the inner edge of the primary beam; down-stems meet the corresponding inner edge from the opposite side.
- Primary groups are built from ordered MusicXML begin, continue, and end markers. Rests and unmarked notes break a group.
- Secondary levels are supported through level 8. MusicXML forward/backward hooks use a 10-unit partial beam length, matching VexFlow's default partialBeamLength.
- This is not a full port of VexFlow's iterative slope-cost optimization, forced partial-beam direction rules, continuation beams, French beams, or stem collision-avoidance pass. Do not describe Android as algorithmically identical to VexFlow.

Core contentHeight is now based on the lowest rendered extent (staff bottom, note/stem allowance, and dynamic text) plus a 24-unit bottom margin. It no longer adds accumulated trailing staff-row and part gaps after the final part. Inter-staff and inter-part gaps remain unchanged.

A regression test was added for final content height. Run Core tests and the consuming Android app build before treating the geometry as device-verified.


## 12. Stem length and notehead attachment (updated)

The native stem geometry follows the relevant single-note rules from the bundled VexFlow 5.11.0 implementation:

- The default stem height is 35 logical units at the current 10-unit staff-line spacing (3.5 staff spaces).
- For a single note, stem extension is added only when the note lies farther than 3.5 staff spaces from the staff middle in the stem direction. The resulting length is equivalent to max(35, directionalDistance) at the current scale; do not add an extra 1.5 staff spaces to the distance.
- For Bravura's standard noteheads, the vertical stem anchor is the notehead midline. Do not start an up-stem at the glyph's top ink bound or a down-stem at its bottom ink bound; those points create a visibly incorrect edge attachment.
- The horizontal stem centerline is placed half the 1.5-unit stem width inside the outer notehead edge. The visible stroke edge therefore meets the notehead edge.
- Stem stroke width is 1.5 logical units and uses a butt cap, matching VexFlow's default stem stroke more closely than a rounded cap.
- Beam geometry reuses the same StemGeometry.x and the beam-calculated tip. The beam line, not the standalone length calculation, controls the tip of a beamed stem.
- The current renderer uses Bravura's standard midline anchor for the notehead shapes it supports. It does not yet consume arbitrary SMuFL stemUpSE / stemDownNW anchor metadata for every alternate font or custom glyph. Non-Bravura fonts and unusual notehead designs need separate anchor data before claiming exact VexFlow parity.
- Flag glyphs are still drawn by the native custom path implementation. Their optical shape/extension is not a full port of VexFlow's flag-glyph metrics.

Validation: compare up/down stems on staff lines, spaces, and ledger lines, plus flagged notes and beamed notes. Check both notehead attachment and total visible length; a correct numerical stem length can still look different if the selected glyph's actual ink bounds differ.


## 13. Measure-number engraving (updated)

The measure-number target is the current Web App VexFlow 5.11.0 output, not a generic bar-number convention.

### Web reference: VexFlow

- The Web App's `webapp/index.php` calls `stave.setMeasure(Mi + 1)` only when `Mi > 0`. Therefore the opening measure has no visible number, while every later measure is numbered (2, 3, 4, ...).
- VexFlow's `Stave.setMeasure` stores the value; `Stave.draw` renders it centered on the stave's left edge (`Stave.x`) using `measureText` to center the text.
- The baseline is `getYForTopText(0) + 3`. With VexFlow's default `spaceAboveStaffLn = 4`, `topTextPosition = 1`, and the current 10-unit staff spacing, this resolves to 7 logical units above the top staff line.
- The Stave text style is 8pt, equivalent to approximately 10.67 CSS px. Its preferred text face is Academico (with Bravura as fallback).

### OSMD comparison

- The bundled OSMD reference enables measure numbers by default, uses XML measure numbers by default, and suppresses the ordinary opening number 1. It can still show a non-default printed number on the first measure.
- OSMD's default `MeasureNumberLabelOffset = 2` is an interval setting (also exposed through the `measureNumberInterval` option). It is a separate numbering policy and is not copied into Android because the current Web App explicitly labels every measure after the first.
- OSMD positions labels with left-bottom alignment and a skyline collision check. That is a more complete page/system engraving algorithm; Android currently keeps a simple linear staff and anchors the label to the measure start. Do not claim skyline-equivalent placement.

### Android implementation

- `MeasureLayout.displayNumber` returns no label for the default first-measure number 1; it preserves an explicit non-default XML number on the first measure and returns the source/fallback number for every later measure.
- Draw the label only on staff 1, centered at `measure.left`, with baseline `staff.top - 7f`.
- Use 10.67 logical units for the text size to match VexFlow's 8pt Stave font. Academico is not bundled in Android, so the current renderer uses the platform serif face as a documented approximation; Bravura remains the music-glyph font.
- Keep measure order, XML numbering, note positions, hit-testing, and playback timing unchanged.

Validation should include a normal score numbered 1, 2, 3, ... (expect no 1 and visible 2 onward), plus a score whose first XML measure has an explicit non-default number (expect that number to remain visible). Compare the label center and baseline against the VexFlow reference at the same staff spacing.


## 14. Ledger-line positions (updated)

### VexFlow 5.11 reference

The web renderer delegates ledger-line placement to `StaveNote.getLedgerLines()`:

- It reads the highest and lowest notehead staff-line positions.
- Above the staff, it iterates from staff position 6 upward; below the staff, it iterates from position 0 downward.
- It creates a ledger line only for those out-of-staff positions. The top and bottom staff lines are not themselves ledger lines.
- A note in the immediately adjacent staff space can require the nearest outside ledger line as a guide, but must never cause a duplicate line to be drawn on the outermost staff line.

### Android defect and correction

The previous `ScoreCanvasView.drawLedgerLines()` started its upper loop at `staffTop` and its lower loop at `staffBottom`. Therefore any note just outside the staff drew a short duplicate line directly over the top/bottom staff line. This is the extra line visible in the Android capture but absent in the VexFlow capture.

The replacement `LedgerLineGeometry.positions()` starts at `staffTop - staffLineSpacing` above and `staffBottom + staffLineSpacing` below. It uses the same staff-position threshold behavior as VexFlow: for every complete staff-space of notehead displacement outside the staff, add the corresponding ledger line, including the nearest ledger line for a note in the space beyond it. It never returns the outermost staff-line coordinate.

### Regression coverage

`LedgerLineGeometryTest` verifies:
- Notes inside the staff and in the immediately adjacent spaces do not create an extra line on a staff boundary.
- The first ledger line is one complete staff-space beyond the top/bottom staff line.
- Notes farther outside receive the same sequence of ledger-line positions as VexFlow.

The note pitch mapping, notehead position, note spacing, and hit-testing are unchanged. The existing fixed ledger-line horizontal span is also unchanged; this correction is specifically for vertical placement/count.


## 15. Rest engraving (updated)

### OSMD comparison and default staff positions

The visual reference for the current comparison is the bundled OSMD renderer. In the first two measures of the Clementi Sonatina fixture, the lower piano part contains a quarter rest followed by a half rest in each measure. Neither rest contains `display-step` or `display-octave`, so OSMD uses its normal default rest placement rather than a MusicXML override.

For a five-line staff, the default vertical anchors are:
- Whole rest: hangs from the fourth line (zero-based line 3 from the top).
- Half rest: sits on the middle line (zero-based line 2).
- Quarter and shorter rests: centered on the middle line.

### Android defect and correction

- Android previously used line 4 for whole rests and line 3 for half and shorter rests. This placed the half/quarter rests one full staff space too low compared with the OSMD reference.
- The corrected geometry uses line 3 for whole rests and line 2 for half and shorter rests. The correction is staff-relative, so it applies equally to treble, bass, and C-clef staves; it does not depend on the clef's pitch naming.
- Explicit MusicXML rest display positions remain a separate override: when both `display-step` and `display-octave` are present, the layout shifts the glyph from its duration-specific default by the parsed staff-grid displacement.
- Glyph size remains 40 logical units. Dot glyphs retain the duration-specific offsets and Bravura augmentation-dot rendering.

The first two measures of the lower piano part are the regression case: their default quarter and half rests must be centered on the middle staff line in Android, matching OSMD. The change does not alter rest duration, timing, voice, staff, selection, hit-testing, or playback.

Regression tests verify whole-rest hanging position, middle-line placement for half and shorter rests, duration fallback, glyph size, and dot offsets.

**Device validation (2026-12-19):** The project owner confirmed that the Android test was successful. The default quarter- and half-rest positions in the first two measures of the lower piano part were visually checked and confirmed against the OSMD reference.

## 16. MusicXML rest display position (OSMD comparison)

### OSMD reference in `o/opensheetmusicdisplay.min.js`

- The bundled OSMD parser's `VoiceGenerator.addRestNote` reads `display-step` and `display-octave` as direct children of `rest`.
- It creates a pitch for the rest only when **both** values are present. An incomplete pair is treated as no explicit display pitch.
- The pitch is passed into the graphical note model, so the rest can use the same active staff/clef pitch grid as notes. OSMD also exposes independent rest-alignment and collision rules; its bundled default is `AlignRests = Never`, while optional alignment modes are not equivalent to simply assigning a fixed vertical offset.
- OSMD's `display-step` parsing for unpitched notes is a separate percussion path and must not be confused with rest positioning.

### Kotlin implementation

- `Rest.displayPitch` preserves the optional written display pitch without changing duration, timing, voice, staff, playback, or measure-rest semantics.
- `MusicXmlParser` reads the two child elements from inside `rest`, and accepts the pair only when both are valid. A partial pair falls back to the existing default position, matching OSMD's parser behavior.
- `NotationLayoutEngine` maps the display pitch through the active clef change and its actual MusicXML clef line, using the same diatonic staff-grid calculation as pitched notes. This supports treble, bass, C clefs, and clef changes rather than assuming treble clef.
- `ScoreCanvasView` shifts the duration-specific VexFlow default rest baseline by the calculated staff-grid displacement. With no display pitch, the existing VexFlow duration defaults remain unchanged.
- The web renderer currently constructs rests at a fixed `B4` key and does not parse these MusicXML display fields. This change intentionally improves native Kotlin's MusicXML fidelity; it does not claim web/Kotlin parity for custom rest positions.

Regression tests cover complete and incomplete XML display-position pairs, and custom positions on treble and bass staves. This implements the OSMD parsing contract, but it does not port OSMD's full multi-voice rest collision/vertical alignment algorithm. Visual comparison is still required for overlapping voices and densely populated measures.


## 17. Accidental engraving and collision spacing (updated)

### MusicXML and glyph coverage

- The parser preserves the MusicXML `<accidental>` text on each note; it does not normalize unsupported accidental names to natural.
- Android maps standard accidentals to Bravura SMuFL glyphs: natural, sharp, flat, double sharp/flat (including `sharp-sharp` and `flat-flat` aliases), triple sharp/flat, natural-sharp, natural-flat, quarter-tone sharp/flat, three-quarter-tone sharp/flat, sori, and koron.
- Glyph names are checked against the bundled Bravura glyph-name map. Unknown values retain the text fallback rather than silently becoming a natural sign.
- The bundled OSMD build recognizes a wider SMuFL accidental vocabulary than the current Android and Web wrapper mappings. This change improves common and selected microtonal Android symbols; it does not claim complete OSMD accidental coverage.

### Accidental placement

- Accidental symbols are measured using the active Bravura font at the renderer's 21-unit accidental size.
- Notes sharing the same staff and horizontal onset are grouped. Their accidental glyph bounds are compared vertically; symbols that would overlap are assigned separate horizontal columns to the left of the noteheads.
- Column widths use measured glyph advances, so wide symbols such as double/triple accidentals reserve more room than a single sharp or flat.
- The layout engine reserves conservative horizontal space for every accidental in a simultaneous event, including dense chords. This keeps the following event from being positioned over the accidental run.
- Notehead positions, pitch alterations, playback, and MusicXML source values are unchanged.

### Key-signature prefix reservation

- Key-signature drawing continues to use the established sharp/flat order and clef-relative staff positions.
- Prefix width reservation is increased to account more safely for measured Bravura glyph advances and inter-symbol gaps. The drawing path still measures the actual glyph run before placing the time signature.
- Custom MusicXML key signatures expressed through `key-step` / `key-alter` are not yet represented by the Android `KeySignature` model; this change covers conventional fifths-based signatures.

### Regression coverage and remaining comparison

- `AccidentalLayoutGeometryTest` verifies that vertically colliding chord accidentals use separate columns, non-colliding symbols share a column, and measured glyph widths determine column spacing.
- `NotationLayoutTest` verifies that a chord with multiple accidentals reserves more horizontal space than a single accidental.
- Compare the same notes and chords in OSMD, Web VexFlow 5.11, and Android. OSMD's skyline/collision engine is more comprehensive; the native algorithm is a targeted chord-accidental collision pass, not a complete port of OSMD or VexFlow.


## 18. Full MusicXML key signatures and accidental collision columns (updated)

### MusicXML key-signature model

The Android model now retains the complete key-signature structures needed by the MusicXML 4.0 `<key>` content model:

- Traditional signatures: `fifths`, `mode`, optional `cancel`, and the cancellation `location`.
- Non-traditional signatures: ordered `key-step` / `key-alter` pairs, optional `key-accidental`, and its optional `smufl` glyph-name override.
- `key-octave` entries retain their one-based signature-element number, octave, and `cancel="yes"` state. The octave override is applied to the referenced symbol, including cancellation symbols.
- The `number` attribute is retained as a staff number. An unnumbered signature applies to all staves; numbered signatures override only their target staff.
- `print-object="no"` is retained and suppresses drawing without discarding the signature from the score model.
- Key changes are retained at their actual MusicXML cursor position, including changes in the middle of a measure. The layout reserves horizontal room at those event positions and the Canvas draws the key change before the following note event.

The renderer supports traditional fifths through eight accidentals (the eighth is rendered as a double accidental), cancellation naturals, custom altered steps, explicit accidental names, and Bravura SMuFL overrides. When a custom alteration has no explicit display accidental, the renderer derives a glyph for common semitone and quarter-tone values. Arbitrary fractional alterations without a representable Bravura glyph or a MusicXML `key-accidental` / `smufl` override remain preserved in the model but cannot be guaranteed an exact conventional glyph.

### Key-signature placement

- Standard fifths retain their conventional sharp/flat order and clef-relative default octaves.
- Custom entries retain MusicXML order. `key-octave number` overrides the default octave for the corresponding entry.
- Each glyph is measured from the bundled Bravura typeface; horizontal spacing is based on the actual glyph advance, not a fixed width shared by every accidental.
- Staff-specific signatures are selected independently for each staff. A global signature is used on staves without a staff-specific override.
- Cancellation signs are drawn before the new signature by default. `location="right"` draws them after it; `before-barline` is treated as left for mid-measure key changes, as specified by MusicXML.
- When a traditional signature changes to C major / A minor (zero fifths), Android infers the required natural cancellation from the previous traditional signature even if the optional MusicXML `cancel` element is omitted. Explicit `cancel` data always takes precedence.

### Accidental collision algorithm

The previous Android greedy glyph-height stack has been replaced with a native implementation of the accidental-column strategy found in the bundled VexFlow formatter used by the repository's OSMD/VexFlow reference bundle:

- Accidentals are grouped by staff entry and sorted by diatonic staff position.
- Accidentals on the same staff position share a line group; unison notes with the same accidental glyph share one displayed sign.
- Collision thresholds account for the special vertical extents of flat and double-sharp signs instead of relying only on a generic glyph-height rectangle.
- The VexFlow column patterns for groups of one through six staff positions are represented, including the spaced-out triad/tetrachord/pentachord/hexachord cases.
- Larger clusters use the same increasing line-distance search to determine a safe repeating column interval.
- Column widths are computed from measured glyph advances, including multiple accidentals on one staff position. The resulting columns are placed to the left of the noteheads with explicit inter-column spacing.
- MusicXML accidental `smufl` overrides are honored for note accidentals as well as key-signature accidentals.

This is a targeted native port of the accidental-column rules, not a claim that the Android linear Canvas renderer implements OSMD's entire page/system skyline engine. OSMD also performs broader collision work for lyrics, dynamics, slurs, ties, expressions, and system/page layout; those independent engraving systems are outside this key-signature/accidental change.

### Regression coverage

- Parser tests cover traditional and non-traditional signatures, paired `key-step` / `key-alter` data, optional `key-accidental smufl`, staff numbers, cancellation values and locations, octave overrides including cancellation octaves, and note-accidental SMuFL overrides.
- Parser and layout tests cover mid-measure key changes and confirm that those positions receive independent horizontal spacing.
- Android geometry tests cover collision-column assignment, flat-line thresholds, wide-glyph spacing, and unison-sign sharing behavior.
- Device comparison is still required for custom microtonal signatures, all supported clefs and clef lines, cancellation order, dense chords, and multi-staff scores.


## 19. Dynamic marks and crescendo/diminuendo wedges

Android now models MusicXML dynamics as engraved direction objects instead of plain tag-name strings.

- Standard marks (including compound forms such as `ppp`, `sfz`, `rfz`, `sfp`, and `ffff`) and `other-dynamics` text are preserved; custom text is rendered verbatim.
- Direction `offset` is converted from MusicXML divisions and applied to the absolute musical position. Staff and voice associations are retained.
- Mark/group placement, default and relative x/y, font size/family/style/weight, color, and `print-object` are retained. Numeric MusicXML font sizes are converted from points to Android logical pixels.
- Layout reserves horizontal event space based on the visible text run, uses above/below placement, and applies explicit MusicXML position offsets. Canvas honors the requested font styling and color with a serif italic engraving fallback.
- `print-object="no"` marks remain in the parsed score but are omitted from layout and drawing.
- MusicXML `wedge` start/stop pairs are matched by part, staff, and number. Crescendo and diminuendo hairpins are drawn with MusicXML spread, line type, placement, and niente state.

The current `webapp/index.php` initializes VexFlow but has no dedicated dynamic-mark rendering pass; the web wrapper is therefore not a parity baseline for this feature. OSMD/VexFlow engraving conventions are used as references, while the Android implementation remains native Canvas. Regression tests cover compound/custom marks, MusicXML positioning/font metadata, print suppression, wedge pairing, and hairpin geometry.


## 20. Directions at measure boundaries

Musical positions are assigned to half-open measure intervals: the measure start is inclusive and its end is exclusive. A direction or dynamic placed exactly at a barline therefore belongs to the following measure, never the preceding one. Dynamic event spacing follows the same boundary rule.

Regression coverage places a dynamic at the opening position of the second measure and verifies that its x-position and reserved event spacing belong to that measure.


## 21. OSMD-style dynamic collision placement

Instantaneous dynamics use the OSMD engraving defaults as a reference: `ContinuousDynamicTextHeight = 2.3` staff-space units and bold-italic text styling for the text fallback. In the native layout, the default logical height is scaled from the configured staff-line spacing (`2.3 × staffLineSpacing)); explicit MusicXML font sizes continue to take precedence.

Dynamic placement now evaluates only score elements whose horizontal bounds overlap the dynamic label. The native collision geometry accounts for notehead bounds, stem direction and extent, flags, rests, and articulations. The baseline is placed below the resulting local bottomline (or above the local skyline), with a label-height allowance and spacing margin. This replaces the earlier fixed-distance/center-point estimate that could let a dynamic collide with a notehead or stem.

This is a focused native approximation of OSMD's `SkyBottomLineCalculator` behavior, not a port of its complete page-level skyline engine. Regression tests cover downward-stem clearance, the OSMD-derived default text height, and ignoring notes outside the label's horizontal collision span.


## 22. Dynamics between grand-staff systems

A below-staff dynamic attached to an upper staff must not overlap the five staff lines of the next staff in the same part. The layout first checks whether the complete dynamic glyph/text box and its clearance fit inside the inter-staff gap. If not, it moves the mark below the next staff and includes horizontally overlapping note/stem extents on that staff in the clearance calculation. This avoids placing a piano dynamic such as `p` across the lower staff lines when the inter-staff gap is too small.

Regression coverage uses a two-staff piano score with a below-staff `p` attached to staff 1 and a simultaneous note on staff 2; the dynamic must be placed fully below staff 2.
