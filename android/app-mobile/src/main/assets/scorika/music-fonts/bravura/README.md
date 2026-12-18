# Bravura SMuFL assets

Scorika bundles the Bravura music font, its font-specific metadata, and the standard SMuFL metadata used to resolve canonical glyph names to Unicode code points.

## Included files

- `../../fonts/Bravura.otf` — Bravura music-symbol OpenType font.
- `../../fonts/OFL.txt` — SIL Open Font License 1.1.
- `../../fonts/FONTLOG.txt` — upstream font history.
- `Bravura.json` — Bravura-specific engraving defaults, glyph bounding boxes, advance widths, anchors, alternates, ligatures, optional glyphs, and sets.
- `glyphnames.json` — canonical SMuFL glyph-name to code-point mapping; loaded by the native Android renderer.
- `classes.json` — SMuFL glyph classes.
- `ranges.json` — SMuFL glyph ranges and groupings.

## Upstream sources

Bravura font and font-specific metadata: https://github.com/steinbergmedia/bravura

- Font release: **Bravura 1.482**, dated 24 August 2026.
- Font: https://github.com/steinbergmedia/bravura/blob/master/redist/otf/Bravura.otf
- Bravura metadata: https://github.com/steinbergmedia/bravura/blob/master/redist/Bravura.json

SMuFL standard metadata: https://github.com/w3c-cg/smufl/tree/gh-pages/metadata

The three SMuFL metadata files are specification resources, not files distributed in the Bravura font release.

## Android renderer

`ScoreCanvasView` loads `scorika/fonts/Bravura.otf` and resolves glyph names through `scorika/music-fonts/bravura/glyphnames.json`. The current native renderer uses Bravura for clefs, key-signature accidentals, time-signature digits, noteheads, rests, accidentals, articulations, and ornaments. Staff geometry, stems, beams, barlines, hit testing, and horizontal scrolling remain native Canvas operations.

## License

Bravura is licensed under SIL Open Font License 1.1. Keep the included `OFL.txt` and `FONTLOG.txt` with the font. The reserved font name Bravura may not be used for a modified font without permission.
