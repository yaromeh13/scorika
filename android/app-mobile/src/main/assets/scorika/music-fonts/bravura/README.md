# Bravura SMuFL assets

Scorika bundles the official Bravura reference music font and its matching SMuFL metadata.

## Bundled files

- `../fonts/Bravura.otf` — Bravura music-symbol font.
- `Bravura.json` — complete official Bravura metadata document: engraving defaults, glyph bounding boxes, advance widths, anchors, alternates, ligatures, optional glyphs, and sets.
- `../fonts/OFL.txt` — SIL Open Font License 1.1.
- `../fonts/FONTLOG.txt` — upstream font history and version notes.

## Version and source

The metadata reports **Bravura 1.482**. The font, metadata, license, and font log are taken from the official Steinberg repository:

- https://github.com/steinbergmedia/bravura/blob/master/redist/otf/Bravura.otf
- https://github.com/steinbergmedia/bravura/blob/master/redist/Bravura.json
- https://github.com/steinbergmedia/bravura/blob/master/redist/OFL.txt
- https://github.com/steinbergmedia/bravura/blob/master/redist/FONTLOG.txt

The upstream distribution provides one `Bravura.json` metadata file. Separate `glyphnames.json`, `classes.json`, and `ranges.json` files are not part of this distribution; the relevant metadata is represented by the official JSON and the SMuFL specification.

## Android asset paths

- `scorika/fonts/Bravura.otf`
- `scorika/fonts/OFL.txt`
- `scorika/fonts/FONTLOG.txt`
- `scorika/music-fonts/bravura/Bravura.json`

These are bundled assets. Application code still needs to load the font and metadata before using them for engraving.

## License

Bravura is distributed under the SIL Open Font License 1.1. Keep the accompanying license and font log with the font. The reserved font name **Bravura** applies to modified font versions as described in the license.
