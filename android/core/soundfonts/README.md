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

Android's standard main-assets source set packages these generated files into the app. They are therefore available at runtime under the asset directory `soundfont/` (for example, `soundfont/FluidR3_GM.sf2`). The compressed `.flacy` files remain build inputs in `android/core/soundfonts/`; they are not the runtime SoundFont assets and are not directly loadable by FluidSynth.

At runtime, `SoundFontStore.listAll(context)` enumerates every `.sf2` file in the bundled `assets/soundfont/` directory and the user's private `filesDir/soundfonts/` directory. When a bundled bank is selected, `resolveForLoad()` lazily copies that one asset to `cacheDir/soundfont/` to provide FluidSynth with a real filesystem path. User-provided files are loaded from their private files directory. `SoundFontManager.select()` calls the shared audio engine's `loadSoundFont(path)` and updates the current display name only when the engine reports success.

The five Home/CPiano quick instrument buttons do not load five different SF2 files. They select GM programs (Violin 40, Flute 73, Grand Piano 0, Marimba 12, Vibraphone 11) on channel 0 of whichever SoundFont is currently loaded.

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
