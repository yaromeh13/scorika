@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -STA -File "%~dp0Myket-SDK-Installer.ps1"
if errorlevel 1 (
  echo.
  echo Myket SDK Installer exited with an error.
  pause
)
endlocal
