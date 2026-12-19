param(
    [string]$StudioPath = "",
    [int]$Port = 8765
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Server = Join-Path $Root "android-sdk-myket-proxy.py"
$Csv = Join-Path $Root "sdk-archives.csv"
$RawCsv = "https://raw.githubusercontent.com/yaromeh13/scorika/main/sdk-archives.csv"
$BaseUrl = "http://127.0.0.1:$Port/"

if (-not (Test-Path $Server)) { throw "Proxy script not found: $Server" }

# Refresh the mirror index from the Scorika repository.
try {
    Invoke-WebRequest -Uri $RawCsv -OutFile $Csv
} catch {
    if (-not (Test-Path $Csv)) {
        throw "Could not download sdk-archives.csv and no cached copy exists. $($_.Exception.Message)"
    }
    Write-Warning "Could not refresh sdk-archives.csv; using the existing local copy."
}

$Python = (Get-Command python.exe -ErrorAction SilentlyContinue).Source
if (-not $Python) { throw "Python 3 was not found. Install Python 3 and enable 'Add Python to PATH'." }

# If a previous proxy is already listening, reuse it.
$Health = $false
try {
    $null = Invoke-WebRequest -Uri ($BaseUrl + "health") -TimeoutSec 2
    $Health = $true
} catch {}

if (-not $Health) {
    $Log = Join-Path $Root "myket-sdk-proxy.log"
    $PidFile = Join-Path $Root "myket-sdk-proxy.pid"
    $Args = "`"$Server`" --csv `"$Csv`" --port $Port"
    $ErrorLog = Join-Path $Root "myket-sdk-proxy-error.log"
    $Process = Start-Process -FilePath $Python -ArgumentList $Args -WorkingDirectory $Root -WindowStyle Hidden -PassThru -RedirectStandardOutput $Log -RedirectStandardError $ErrorLog
    Set-Content -Path $PidFile -Value $Process.Id -Encoding ascii

    $Ready = $false
    for ($i = 0; $i -lt 20; $i++) {
        Start-Sleep -Milliseconds 500
        try {
            $null = Invoke-WebRequest -Uri ($BaseUrl + "health") -TimeoutSec 2
            $Ready = $true
            break
        } catch {}
    }
    if (-not $Ready) { throw "The local proxy did not start. Check $Log and $ErrorLog" }
}

# Set only for Android Studio launched from this PowerShell process.
$env:SDK_TEST_BASE_URL = $BaseUrl

if (-not $StudioPath) {
    $Candidates = @(
        "$env:ProgramFiles\Android\Android Studio\bin\studio64.exe",
        "$env:LOCALAPPDATA\Programs\Android Studio\bin\studio64.exe",
        "${env:ProgramFiles(x86)}\Android\Android Studio\bin\studio64.exe"
    )
    $StudioPath = $Candidates | Where-Object { Test-Path $_ } | Select-Object -First 1
}
if (-not $StudioPath -or -not (Test-Path $StudioPath)) {
    Write-Host "Proxy is running at $BaseUrl"
    Write-Host "SDK_TEST_BASE_URL is set in this PowerShell window."
    Write-Host "Launch Android Studio from this same PowerShell window, or run:"
    Write-Host '  Start-Process "C:\path\to\studio64.exe"'
    return
}

# Android Studio must be closed before launching it with the new environment.
$Existing = Get-Process studio64 -ErrorAction SilentlyContinue
if ($Existing) {
    Write-Warning "Android Studio is already running. Close all Android Studio windows, then run this script again."
    return
}
Start-Process -FilePath $StudioPath
Write-Host "Android Studio launched with SDK_TEST_BASE_URL=$BaseUrl"
Write-Host "SDK Manager requests will use Myket for matching CSV archives and Google for missing mirror entries."
