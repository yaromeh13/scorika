$ErrorActionPreference = "SilentlyContinue"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$PidFile = Join-Path $Root "myket-sdk-proxy.pid"
if (Test-Path $PidFile) {
    $ProxyPid = [int](Get-Content $PidFile -Raw)
    Stop-Process -Id $ProxyPid -Force
    Remove-Item $PidFile -Force
    Write-Host "Stopped local Android SDK proxy (PID $ProxyPid)."
} else {
    Write-Host "No proxy PID file was found."
}
$env:SDK_TEST_BASE_URL = $null
Write-Host "Cleared SDK_TEST_BASE_URL from this PowerShell session."
