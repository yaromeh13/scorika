# Fluid R3 SoundFonts

Scorika uses the original Fluid R3 General MIDI and GS banks by Frank Wen.

## Files

- `FluidR3_GM.sf2.flacy` — main General MIDI bank (compressed source).
- `FluidR3_GS.sf2.flacy` — supplementary Roland GS bank (compressed source).
- `COPYING` — original MIT license notice.

The two compressed `.flacy` source files are tracked in this directory. They
are FLAC containers holding the original SF2 bytes and are not playable
directly by FluidSynth. The preparation script verifies the SHA-512 checksums
and extracts the plain SF2 files before Android build tasks.

## Android build integration

Run a Debug or Release build from the Android project as usual. The
`:app-mobile:preBuild` task runs:

`android/scripts/prepare-soundfonts.py`

The script places the verified, uncompressed files in:

`android/app-mobile/src/main/assets/soundfont/`

FluidSynth can then load the SF2 files from the app's packaged assets (the
application may copy them to its internal files directory when it needs a
filesystem path).

## Requirements

- Python 3.9 or newer.
- The FLAC command-line utility available as `flac` on `PATH`.
- Internet access on the first build if the compressed files are not already
  present in this directory.

The script downloads pinned files from the upstream preservation repository
only when the corresponding local compressed file is missing or fails its
checksum. Once the files are present locally, preparation works offline.

## Provenance and license

The files are preserved by
[pinkflames/fluid-soundfont](https://github.com/pinkflames/fluid-soundfont),
which documents them as the original Fluid R3 soundfont shipped by
Debian/Ubuntu and Gentoo, verified against the Debian source archive.

Copyright (c) 2000-2002, 2008 Frank Wen. Distributed under the MIT license;
see [COPYING](COPYING). The source repository and its checksum list are the
provenance for the compressed and extracted files.
