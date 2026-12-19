Scorika - Myket Android SDK Installer (Windows)

WHAT THIS DOES
- Reads the existing sdk-archives.csv from the Scorika repository.
- Shows Windows-compatible SDK archive entries from that CSV.
- Downloads selected ZIP files directly from https://maven.myket.ir/.
- Verifies exact archive size and SHA-1 from the CSV before installing.
- Uses package.xml's localPackage path to verify the package identity and choose the SDK destination.
- Keeps a timestamped backup when replacing an existing package folder.

WHAT THIS DOES NOT DO
- Does not run a local proxy, Python server, VPN, or change Windows proxy settings.
- Does not download Google's repository XML or contact Google for package metadata.
- Does not fall back to Google if an item is missing or Myket download fails.
- Does not change Gradle files or project configuration.

REQUIREMENTS
- Windows 10/11 with Windows PowerShell 5.1.
- The existing sdk-archives.csv from the Scorika repository.
- Network access to maven.myket.ir.

INSTALL / RUN
1. Extract this folder anywhere, for example:
   D:\GitHub\scorika\tools\scorika-myket-sdk-installer
2. Keep sdk-archives.csv in the Scorika repository root:
   D:\GitHub\scorika\sdk-archives.csv
   The script searches its own folder and parent folders for the CSV.
3. Double-click Start-Myket-SDK-Installer.bat.
4. Check the Android SDK path. The default is:
   C:\Users\Yaromeh\Documents\AndroidSDK
5. Search/filter packages, select one or more, then click Download and Install Selected.
6. Close and reopen Android Studio or refresh SDK Manager after installation.

IMPORTANT
- Only entries hosted on maven.myket.ir are accepted.
- Windows-specific archives are selected; OS-specific Linux/macOS archives are excluded.
- Shared archives without an OS suffix are also listed.
- The installer stops if archive size/checksum does not match, if ZIP paths are unsafe,
  or if package.xml does not identify the expected package_path.
- Existing package folders are renamed to *.myket-backup-TIMESTAMP before replacement.
- Backups are retained for manual rollback; they are not automatically deleted.
