# Scorika Android SDK Myket Proxy (Windows)

This helper lets Android Studio's SDK Manager use Myket-hosted archives when a
matching filename exists in `sdk-archives.csv`. The official Google repository
metadata remains live and is proxied locally; archive URLs are rewritten only
for entries found in the CSV. Packages absent from the CSV continue to download
from Google's official repository.

## Requirements

- Windows 10/11
- Python 3 on `PATH`
- Internet access to `maven.myket.ir` and `dl.google.com`
- Android Studio

## Start

1. Close every Android Studio window.
2. Extract this folder to `D:\GitHub\scorika\tools\android-sdk-myket-proxy`. Keep the existing `sdk-archives.csv` in the Scorika repository root (`D:\GitHub\scorika\sdk-archives.csv`).
3. Open PowerShell in this folder.
4. If Windows blocks the script for this session, run:
   `Set-ExecutionPolicy -Scope Process Bypass`
5. Run:
   `.\Start-AndroidStudio-Myket.ps1`

The script reads the local `sdk-archives.csv` from the repository root (or
from beside the scripts). It does not download the CSV from GitHub. Then it
starts a local proxy bound only to `127.0.0.1:8765`, sets
`SDK_TEST_BASE_URL` for the launched Android Studio process, and launches
Android Studio when it finds the default installation path. If Studio is installed elsewhere, pass its path:

`.\Start-AndroidStudio-Myket.ps1 -StudioPath "C:\path\to\studio64.exe"`

In Android Studio, open **Tools > SDK Manager** and install/update packages
normally. Do not change `settings.gradle.kts` for this.

## Stop

Run:

`.\Stop-AndroidStudio-Myket.ps1`

Then close Android Studio. The proxy process is stopped and the per-user
`SDK_TEST_BASE_URL` variable is cleared if present.

## Important behavior and limitations

- The proxy does not fabricate SDK package metadata. It fetches Google's
  repository XML and rewrites archive URLs only when the archive filename is
  present unambiguously in the Myket CSV.
- Packages missing from the CSV (for example some system images or newly
  published packages) fall back to Google's original download URL. Therefore
  this is "Myket wherever the CSV has a match", not a guarantee that every
  single SDK byte comes from Myket.
- The CSV is read from your local Scorika checkout; no GitHub request is made to obtain it.
- The CSV may contain several operating-system variants. The official SDK
  metadata selects the archive for the current host OS; the proxy maps by exact
  archive filename.
- Android Studio's `SDK_TEST_BASE_URL` hook is a testing/implementation
  override in Android SDK tooling, not a documented stable end-user setting.
  A future Android Studio/SDK Manager version could stop honoring it.
- SDK Manager still verifies archives using the checksum in Google's metadata.
  If Myket's copy differs from Google's archive, installation should fail
  checksum validation rather than silently install altered contents.
- This is a local helper; it does not modify project Gradle files, Android SDK
  contents, or global proxy settings.

## Troubleshooting

- Check `myket-sdk-proxy.log` in this folder.
- Open `http://127.0.0.1:8765/health` in a browser; it should report that the
  proxy is running.
- If Studio was already open, close it completely and launch it through the
  PowerShell script so it inherits `SDK_TEST_BASE_URL`.
