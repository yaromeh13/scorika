# Bravura SMuFL assets

Official Bravura music-notation assets bundled with Scorika.

## Included files

- `../../fonts/Bravura.otf` — primary Bravura SMuFL music-symbol OpenType font.
- `../../fonts/OFL.txt` — SIL Open Font License 1.1.
- `../../fonts/FONTLOG.txt` — upstream font history.
- `Bravura.json` — official consolidated SMuFL metadata, including engraving defaults, glyph bounding boxes, advance widths, anchors, alternates, ligatures, optional glyphs, and sets.

## Upstream and version

Source: https://github.com/steinbergmedia/bravura

Metadata and font release: **Bravura 1.482**, dated 24 August 2026.

- Font: https://github.com/steinbergmedia/bravura/blob/master/redist/otf/Bravura.otf
- Metadata: https://github.com/steinbergmedia/bravura/blob/master/redist/Bravura.json
- License: https://github.com/steinbergmedia/bravura/blob/master/redist/OFL.txt
- Font log: https://github.com/steinbergmedia/bravura/blob/master/redist/FONTLOG.txt

The upstream distribution supplies one consolidated `Bravura.json`; separate `glyphnames.json`, `classes.json`, and `ranges.json` files are not part of that release. Glyph names and code-point assignments are defined by the SMuFL specification.

## License

Bravura is licensed under SIL Open Font License 1.1. Keep the included `OFL.txt` and `FONTLOG.txt` with the font. The reserved font name Bravura may not be used for a modified font without permission.

## Android asset paths

- `scorika/fonts/Bravura.otf`
- `scorika/fonts/OFL.txt`
- `scorika/fonts/FONTLOG.txt`
- `scorika/music-fonts/bravura/Bravura.json`

These files are bundled resources. Runtime loading and integration with the engraving renderer are separate work.
