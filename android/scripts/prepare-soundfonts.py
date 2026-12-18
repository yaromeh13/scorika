#!/usr/bin/env python3
"""Prepare Fluid R3 SoundFonts for the Android app.

Downloads the pinned FLACy source files into android/core/soundfonts when absent,
verifies both compressed and decompressed SHA-512 hashes, then writes plain SF2
files into app-mobile/src/main/assets/soundfont before Android build tasks run.
"""
from __future__ import annotations

import hashlib
import shutil
import subprocess
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE_DIR = ROOT / "core" / "soundfonts"
ASSETS_DIR = ROOT / "app-mobile" / "src" / "main" / "assets" / "soundfont"
UPSTREAM = "https://raw.githubusercontent.com/pinkflames/fluid-soundfont/main/original"

SOUNDFONTS = (
    {
        "name": "FluidR3_GM",
        "compressed_sha512": "3233ea80c40410bbe1318c1a08e993821dd9d8ebc4fdd5449e117c61dcb288b2ba28552312537ee8cb941c451d1935eb4d805aa342f5d139d934dfe9a284acb9",
        "sf2_sha512": "023cca1683ae18376999ae8121fbfbd134f345b6539e32b2eaa91929e23695785798e9983aaa1bb1e2c88587c8d5b172e4a041b505fff3fbd8bd17314cb8c4e3",
    },
    {
        "name": "FluidR3_GS",
        "compressed_sha512": "f24a1e97dff65aa6553913c076a8af17ddb484ff4de8dd5ede036fd9f9bee46d37e87809de4a1ab0423eff6dab82a8a02b56ae04dd4577ed78aab58cca866519",
        "sf2_sha512": "7b09d1a3741528c8dab77d74ecd424325c4db9e32b9a8a3a1b018f600aee871d0c6e56b3b098ee58312b40809c78d3e85876d42e1f5c7d5f10857ebae5ad6967",
    },
)


def sha512(path: Path) -> str:
    digest = hashlib.sha512()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def download_if_needed(name: str, expected_hash: str) -> Path:
    SOURCE_DIR.mkdir(parents=True, exist_ok=True)
    target = SOURCE_DIR / f"{name}.sf2.flacy"
    if target.exists() and sha512(target) == expected_hash:
        return target

    url = f"{UPSTREAM}/{name}.sf2.flacy"
    temporary = target.with_suffix(target.suffix + ".part")
    print(f"Downloading {url}")
    try:
        request = urllib.request.Request(url, headers={"User-Agent": "Scorika-SoundFont-Setup"})
        with urllib.request.urlopen(request, timeout=120) as response, temporary.open("wb") as output:
            shutil.copyfileobj(response, output)
        actual_hash = sha512(temporary)
        if actual_hash != expected_hash:
            raise RuntimeError(f"SHA-512 mismatch for {temporary.name}: {actual_hash}")
        temporary.replace(target)
    finally:
        if temporary.exists():
            temporary.unlink()
    return target


def main() -> int:
    flac = shutil.which("flac")
    if not flac:
        print(
            "ERROR: FLAC command-line tool was not found. Install FLAC and make "
            "'flac' available on PATH, then run the Android build again.",
            file=sys.stderr,
        )
        return 2

    ASSETS_DIR.mkdir(parents=True, exist_ok=True)
    for item in SOUNDFONTS:
        name = item["name"]
        source = download_if_needed(name, item["compressed_sha512"])
        output = ASSETS_DIR / f"{name}.sf2"

        if output.exists() and sha512(output) == item["sf2_sha512"]:
            print(f"Verified existing asset: {output}")
            continue

        if output.exists():
            output.unlink()

        command = [
            flac,
            "--force-raw-format",
            "--endian=little",
            "--sign=signed",
            "-d",
            str(source),
            "-o",
            str(output),
        ]
        print(f"Extracting {source.name} -> {output}")
        subprocess.run(command, check=True)

        actual_hash = sha512(output)
        if actual_hash != item["sf2_sha512"]:
            output.unlink(missing_ok=True)
            raise RuntimeError(f"SF2 SHA-512 mismatch for {output.name}: {actual_hash}")
        print(f"Verified {output.name}")

    print(f"SoundFonts are ready in: {ASSETS_DIR}")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"SoundFont preparation failed: {error}", file=sys.stderr)
        raise SystemExit(1)
