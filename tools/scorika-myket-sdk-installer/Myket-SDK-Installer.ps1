param(
    [string]$CsvPath = "",
    [string]$SdkPath = "C:\Users\Yaromeh\Documents\AndroidSDK"
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

function Find-CsvFile {
    param([string]$ExplicitPath)
    if ($ExplicitPath -and (Test-Path -LiteralPath $ExplicitPath -PathType Leaf)) {
        return (Resolve-Path -LiteralPath $ExplicitPath).Path
    }
    $dir = Get-Item -LiteralPath $PSScriptRoot
    for ($i = 0; $i -lt 6 -and $dir; $i++) {
        $candidate = Join-Path $dir.FullName 'sdk-archives.csv'
        if (Test-Path -LiteralPath $candidate -PathType Leaf) { return $candidate }
        $dir = $dir.Parent
    }
    throw 'sdk-archives.csv was not found. Put it in the Scorika repository root or pass -CsvPath.'
}

function Get-WindowsPackages {
    param([string]$Path)
    $rows = Import-Csv -LiteralPath $Path
    $required = @('package_path','package_display_name','package_revision','archive_url','archive_size','archive_checksum')
    foreach ($column in $required) {
        if ($rows.Count -gt 0 -and $rows[0].PSObject.Properties.Name -notcontains $column) {
            throw "CSV column is missing: $column"
        }
    }
    $result = foreach ($row in $rows) {
        $url = [string]$row.archive_url
        if (-not $url) { continue }
        $uri = $null
        if (-not [Uri]::TryCreate($url, [UriKind]::Absolute, [ref]$uri)) { continue }
        if ($uri.Host -ne 'maven.myket.ir' -or $uri.Scheme -ne 'https') { continue }
        $file = [IO.Path]::GetFileName($uri.AbsolutePath)
        if ($file -notmatch '(?i)\.zip$') { continue }
        # Exclude non-Windows archives. Generic archives (without an OS marker) are shared packages.
        if ($file -match '(?i)(linux|darwin|macos|mac[-_]|osx)') { continue }
        $hasWindowsMarker = $file -match '(?i)(windows|win[-_.])'
        if (-not $hasWindowsMarker -and $file -match '(?i)(linux|darwin|mac|osx)') { continue }
        $size = 0L
        [void][long]::TryParse([string]$row.archive_size, [ref]$size)
        $revision = [string]$row.package_revision
        $label = '{0}  |  {1}  |  {2}  |  {3}' -f $row.package_display_name, $revision, $row.package_path, $file
        [pscustomobject]@{
            Label = $label
            PackagePath = [string]$row.package_path
            Name = [string]$row.package_display_name
            Revision = $revision
            Url = $url
            FileName = $file
            Size = $size
            Checksum = ([string]$row.archive_checksum).Trim().ToLowerInvariant()
        }
    }
    return @($result | Sort-Object PackagePath, @{Expression={ [version]($_.Revision -replace '[^0-9.]','0') }; Descending=$true}, FileName -Unique)
}

function Get-PackageDestination {
    param([string]$Root, [string]$PackagePath)
    $parts = $PackagePath -split ';'
    if ($parts.Count -eq 0) { throw 'Empty package_path in CSV.' }
    foreach ($part in $parts) {
        if (-not $part -or $part -in @('.', '..') -or $part -match '[/\\:]') {
            throw "Unsafe package_path in CSV: $PackagePath"
        }
    }
    $destination = $Root
    foreach ($part in $parts) { $destination = Join-Path $destination $part }
    return $destination
}

function Install-MyketPackage {
    param(
        [pscustomobject]$Package,
        [string]$Root,
        [scriptblock]$SetStatus
    )
    if ($Package.Url -notmatch '^https://maven\.myket\.ir/') { throw 'Refusing a non-Myket download URL.' }
    if ($Package.Checksum -notmatch '^[0-9a-f]{40}$') { throw "Invalid SHA-1 checksum for $($Package.Name)." }
    if ($Package.Size -le 0) { throw "Invalid archive size for $($Package.Name)." }

    $destination = Get-PackageDestination -Root $Root -PackagePath $Package.PackagePath
    $sdkFull = [IO.Path]::GetFullPath($Root).TrimEnd('\') + '\'
    $destFull = [IO.Path]::GetFullPath($destination)
    if (-not $destFull.StartsWith($sdkFull, [StringComparison]::OrdinalIgnoreCase)) {
        throw 'Resolved installation path is outside the selected Android SDK folder.'
    }

    $work = Join-Path $Root '.myket-installer-work'
    New-Item -ItemType Directory -Force -Path $work | Out-Null
    $download = Join-Path $work $Package.FileName
    $stage = Join-Path $work ([Guid]::NewGuid().ToString('N'))
    $backup = $null
    try {
        & $SetStatus "Downloading $($Package.Name) from Myket..."
        if (Test-Path -LiteralPath $download) { Remove-Item -LiteralPath $download -Force }
        $client = New-Object Net.WebClient
        try { $client.DownloadFile($Package.Url, $download) } finally { $client.Dispose() }

        & $SetStatus 'Checking archive size and SHA-1...'
        $actualSize = (Get-Item -LiteralPath $download).Length
        if ($actualSize -ne $Package.Size) {
            throw "Archive size mismatch. Expected $($Package.Size), received $actualSize bytes. Nothing was installed."
        }
        $actualHash = (Get-FileHash -LiteralPath $download -Algorithm SHA1).Hash.ToLowerInvariant()
        if ($actualHash -ne $Package.Checksum) {
            throw "SHA-1 mismatch. Expected $($Package.Checksum), received $actualHash. Nothing was installed."
        }

        & $SetStatus 'Inspecting archive and extracting safely...'
        $zip = [IO.Compression.ZipFile]::OpenRead($download)
        try {
            foreach ($entry in $zip.Entries) {
                $entryPath = $entry.FullName.Replace('\','/')
                if ($entryPath.StartsWith('/') -or $entryPath -match '(^|/)\.\.(/|$)' -or $entryPath -match '^[A-Za-z]:') {
                    throw "Unsafe path found inside ZIP: $($entry.FullName)"
                }
            }
        } finally { $zip.Dispose() }
        New-Item -ItemType Directory -Path $stage -Force | Out-Null
        [IO.Compression.ZipFile]::ExtractToDirectory($download, $stage)

        $xmlFiles = @(Get-ChildItem -LiteralPath $stage -Filter 'package.xml' -File -Recurse -ErrorAction SilentlyContinue)
        $contentRoot = $null
        if ($xmlFiles.Count -gt 0) {
            $matching = @()
            foreach ($xmlFile in $xmlFiles) {
                try {
                    [xml]$xml = Get-Content -LiteralPath $xmlFile.FullName -Raw
                    $localNode = $xml.SelectSingleNode("//*[local-name()='localPackage']")
                    if ($localNode -and $localNode.GetAttribute('path') -eq $Package.PackagePath) {
                        $matching += $xmlFile
                    }
                } catch { }
            }
            if ($matching.Count -eq 0) {
                throw "The package.xml inside this archive does not identify package '$($Package.PackagePath)'. Nothing was installed."
            }
            $contentRoot = $matching[0].Directory.FullName
        } else {
            $sourceFiles = @(Get-ChildItem -LiteralPath $stage -Filter 'source.properties' -File -Recurse -ErrorAction SilentlyContinue)
            if ($sourceFiles.Count -eq 0) {
                throw 'No package.xml or source.properties was found in the archive. Installation was stopped to avoid placing files in the wrong folder.'
            }
            $contentRoot = $sourceFiles[0].Directory.FullName
        }

        & $SetStatus "Installing into $destination ..."
        $parent = Split-Path -Parent $destination
        New-Item -ItemType Directory -Force -Path $parent | Out-Null
        if (Test-Path -LiteralPath $destination) {
            $backup = $destination + '.myket-backup-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
            Move-Item -LiteralPath $destination -Destination $backup
        }
        try {
            New-Item -ItemType Directory -Force -Path $destination | Out-Null
            $items = @(Get-ChildItem -LiteralPath $contentRoot -Force)
            if ($items.Count -eq 0) { throw 'The package folder inside the archive is empty.' }
            foreach ($item in $items) {
                Move-Item -LiteralPath $item.FullName -Destination $destination
            }
        } catch {
            if (Test-Path -LiteralPath $destination) { Remove-Item -LiteralPath $destination -Recurse -Force }
            if ($backup -and (Test-Path -LiteralPath $backup)) {
                Move-Item -LiteralPath $backup -Destination $destination
                $backup = $null
            }
            throw
        }
        return [pscustomobject]@{ Destination = $destination; Backup = $backup }
    } finally {
        if (Test-Path -LiteralPath $stage) { Remove-Item -LiteralPath $stage -Recurse -Force -ErrorAction SilentlyContinue }
        if (Test-Path -LiteralPath $download) { Remove-Item -LiteralPath $download -Force -ErrorAction SilentlyContinue }
        # Keep previous package backups for manual rollback; remove only the temporary work directory when empty.
        if (Test-Path -LiteralPath $work) {
            $remaining = @(Get-ChildItem -LiteralPath $work -Force -ErrorAction SilentlyContinue)
            if ($remaining.Count -eq 0) { Remove-Item -LiteralPath $work -Force -ErrorAction SilentlyContinue }
        }
    }
}

try {
    $CsvPath = Find-CsvFile -ExplicitPath $CsvPath
    $packages = Get-WindowsPackages -Path $CsvPath
    if ($packages.Count -eq 0) { throw 'No Windows-compatible Myket packages were found in the CSV.' }
} catch {
    [Windows.Forms.MessageBox]::Show($_.Exception.Message, 'Myket SDK Installer', 'OK', 'Error') | Out-Null
    exit 1
}

$form = New-Object Windows.Forms.Form
$form.Text = 'Scorika - Myket Android SDK Installer'
$form.StartPosition = 'CenterScreen'
$form.Size = New-Object Drawing.Size(1120, 720)
$form.MinimumSize = New-Object Drawing.Size(900, 600)
$form.Font = New-Object Drawing.Font('Segoe UI', 9)

$header = New-Object Windows.Forms.Label
$header.Text = 'Install Android SDK packages directly from Myket'
$header.Font = New-Object Drawing.Font('Segoe UI', 14, [Drawing.FontStyle]::Bold)
$header.Location = New-Object Drawing.Point(18, 14)
$header.Size = New-Object Drawing.Size(1000, 30)
$form.Controls.Add($header)

$sdkLabel = New-Object Windows.Forms.Label
$sdkLabel.Text = 'Android SDK location:'
$sdkLabel.Location = New-Object Drawing.Point(20, 58)
$sdkLabel.Size = New-Object Drawing.Size(145, 24)
$form.Controls.Add($sdkLabel)

$sdkBox = New-Object Windows.Forms.TextBox
$sdkBox.Text = $SdkPath
$sdkBox.Location = New-Object Drawing.Point(165, 55)
$sdkBox.Size = New-Object Drawing.Size(790, 26)
$sdkBox.Anchor = 'Top,Left,Right'
$form.Controls.Add($sdkBox)

$browse = New-Object Windows.Forms.Button
$browse.Text = 'Browse...'
$browse.Location = New-Object Drawing.Point(965, 53)
$browse.Size = New-Object Drawing.Size(120, 29)
$browse.Anchor = 'Top,Right'
$browse.Add_Click({
    $dialog = New-Object Windows.Forms.FolderBrowserDialog
    $dialog.Description = 'Select the Android SDK folder'
    $dialog.SelectedPath = $sdkBox.Text
    if ($dialog.ShowDialog() -eq [Windows.Forms.DialogResult]::OK) { $sdkBox.Text = $dialog.SelectedPath }
})
$form.Controls.Add($browse)

$searchLabel = New-Object Windows.Forms.Label
$searchLabel.Text = 'Search:'
$searchLabel.Location = New-Object Drawing.Point(20, 100)
$searchLabel.Size = New-Object Drawing.Size(60, 24)
$form.Controls.Add($searchLabel)

$searchBox = New-Object Windows.Forms.TextBox
$searchBox.Location = New-Object Drawing.Point(80, 97)
$searchBox.Size = New-Object Drawing.Size(500, 26)
$searchBox.Anchor = 'Top,Left,Right'
$form.Controls.Add($searchBox)

$categoryLabel = New-Object Windows.Forms.Label
$categoryLabel.Text = 'Package group:'
$categoryLabel.Location = New-Object Drawing.Point(600, 100)
$categoryLabel.Size = New-Object Drawing.Size(100, 24)
$form.Controls.Add($categoryLabel)

$category = New-Object Windows.Forms.ComboBox
$category.DropDownStyle = 'DropDownList'
$category.Location = New-Object Drawing.Point(700, 97)
$category.Size = New-Object Drawing.Size(385, 26)
$category.Anchor = 'Top,Right'
$category.Items.Add('All groups') | Out-Null
$groups = @($packages | ForEach-Object { ($_.PackagePath -split ';')[0] } | Sort-Object -Unique)
foreach ($group in $groups) { [void]$category.Items.Add($group) }
$category.SelectedIndex = 0
$form.Controls.Add($category)

$list = New-Object Windows.Forms.ListBox
$list.Location = New-Object Drawing.Point(20, 135)
$list.Size = New-Object Drawing.Size(1065, 430)
$list.Anchor = 'Top,Bottom,Left,Right'
$list.SelectionMode = 'MultiExtended'
$list.HorizontalScrollbar = $true
$list.DisplayMember = 'Label'
$form.Controls.Add($list)

$hint = New-Object Windows.Forms.Label
$hint.Text = 'Select one or more packages. Only Windows-compatible entries listed in sdk-archives.csv are shown.'
$hint.Location = New-Object Drawing.Point(20, 575)
$hint.Size = New-Object Drawing.Size(1060, 22)
$hint.Anchor = 'Bottom,Left,Right'
$form.Controls.Add($hint)

$status = New-Object Windows.Forms.Label
$status.Text = "Loaded $($packages.Count) Myket packages. No Google repository is contacted."
$status.Location = New-Object Drawing.Point(20, 605)
$status.Size = New-Object Drawing.Size(800, 24)
$status.Anchor = 'Bottom,Left,Right'
$form.Controls.Add($status)

$install = New-Object Windows.Forms.Button
$install.Text = 'Download and Install Selected'
$install.Location = New-Object Drawing.Point(845, 600)
$install.Size = New-Object Drawing.Size(240, 36)
$install.Anchor = 'Bottom,Right'
$form.Controls.Add($install)

$refreshList = {
    $list.BeginUpdate()
    $list.Items.Clear()
    $term = $searchBox.Text.Trim()
    $groupChoice = [string]$category.SelectedItem
    foreach ($pkg in $packages) {
        if ($groupChoice -ne 'All groups' -and ($pkg.PackagePath -split ';')[0] -ne $groupChoice) { continue }
        if ($term -and $pkg.Label.IndexOf($term, [StringComparison]::OrdinalIgnoreCase) -lt 0) { continue }
        [void]$list.Items.Add($pkg)
    }
    $list.EndUpdate()
}
$searchBox.Add_TextChanged($refreshList)
$category.Add_SelectedIndexChanged($refreshList)
& $refreshList

$install.Add_Click({
    $selected = @($list.SelectedItems)
    if ($selected.Count -eq 0) {
        [Windows.Forms.MessageBox]::Show('Select at least one package.', 'Myket SDK Installer', 'OK', 'Information') | Out-Null
        return
    }
    $root = $sdkBox.Text.Trim()
    if (-not $root) {
        [Windows.Forms.MessageBox]::Show('Select the Android SDK folder first.', 'Myket SDK Installer', 'OK', 'Warning') | Out-Null
        return
    }
    $confirmText = "Install $($selected.Count) package(s) into:`r`n$root`r`n`r`nDownloads will come only from maven.myket.ir. Existing package folders are backed up before replacement. Continue?"
    if ([Windows.Forms.MessageBox]::Show($confirmText, 'Confirm installation', 'YesNo', 'Question') -ne [Windows.Forms.DialogResult]::Yes) { return }

    $install.Enabled = $false
    $browse.Enabled = $false
    $searchBox.Enabled = $false
    $category.Enabled = $false
    $list.Enabled = $false
    $success = 0
    $failed = New-Object System.Collections.Generic.List[string]
    $backups = New-Object System.Collections.Generic.List[string]
    try {
        New-Item -ItemType Directory -Force -Path $root | Out-Null
        foreach ($pkg in $selected) {
            try {
                $setStatus = { param($message) $status.Text = $message; $form.Refresh(); [Windows.Forms.Application]::DoEvents() }.GetNewClosure()
                $result = Install-MyketPackage -Package $pkg -Root $root -SetStatus $setStatus
                $success++
                if ($result.Backup) { $backups.Add($result.Backup) }
            } catch {
                $failed.Add("$($pkg.Name) [$($pkg.Revision)]: $($_.Exception.Message)")
            }
        }
    } finally {
        $install.Enabled = $true
        $browse.Enabled = $true
        $searchBox.Enabled = $true
        $category.Enabled = $true
        $list.Enabled = $true
    }
    $summary = "Installed successfully: $success / $($selected.Count)."
    if ($backups.Count -gt 0) { $summary += "`r`n`r`nExisting package backups retained:`r`n" + ($backups -join "`r`n") }
    if ($failed.Count -gt 0) { $summary += "`r`n`r`nErrors:`r`n" + ($failed -join "`r`n") }
    $status.Text = $summary -replace "`r`n.*", ''
    [Windows.Forms.MessageBox]::Show($summary, 'Myket SDK Installer', 'OK', $(if ($failed.Count -gt 0) {'Warning'} else {'Information'})) | Out-Null
})

[void]$form.ShowDialog()
