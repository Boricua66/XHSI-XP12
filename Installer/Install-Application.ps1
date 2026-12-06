# 2026-12-06: refreshed Beta 2.1 application integrity pins.
# Community beta packaging, 2026-12-06: updated binary hashes.
# XHSI XP12 Community Edition
# XP12 modernization project: Boricua66
# Added during XHSI XP12 development.
# Last recorded development change: 2026-11-30.
# Existing copyright and license notices are preserved.
# SPDX-License-Identifier: GPL-2.0-or-later

param(
    [Parameter(Mandatory=$true)]
    [string]$PackageRoot,

    [Parameter(Mandatory=$true)]
    [string]$InstallDir,

    [Parameter(Mandatory=$true)]
    [string]$XPlaneDir,

    [Parameter(Mandatory=$true)]
    [string]$GlobeDir,

    [Parameter(Mandatory=$true)]
    [string]$JavaExe
)

$ErrorActionPreference = "Stop"

$PackageRoot = [IO.Path]::GetFullPath($PackageRoot)
$InstallDir = [IO.Path]::GetFullPath($InstallDir)
$XPlaneDir = [IO.Path]::GetFullPath($XPlaneDir)
$GlobeDir = [IO.Path]::GetFullPath($GlobeDir)
$JavaExe = [IO.Path]::GetFullPath($JavaExe)

if (Test-Path -LiteralPath $InstallDir) {
    throw "Installation destination already exists."
}

if (!(Test-Path -LiteralPath "$XPlaneDir\X-Plane.exe" -PathType Leaf)) {
    throw "X-Plane executable not found."
}

if (!(Test-Path -LiteralPath $JavaExe -PathType Leaf)) {
    throw "Java runtime not found."
}

if ($JavaExe -match '[^\x20-\x7E]') {
    throw "Java runtime path must use ASCII characters."
}

if (!(Test-Path -LiteralPath (Split-Path $InstallDir) -PathType Container)) {
    throw "Installation parent directory does not exist."
}

$Jar = "$PackageRoot\Application\XHSI-XP12-Community.jar"

if ((Get-FileHash -LiteralPath $Jar).Hash -ne
    "0BD3A364A0A15C68963F8A443710763A4319B1BF281F1373FEFD4391F01CFE15") {
    throw "Application payload integrity failure."
}

$Plugin = "$XPlaneDir\Resources\plugins\XHSI2_plugin\64\win.xpl"

if (!(Test-Path -LiteralPath $Plugin -PathType Leaf)) {
    throw "Required XHSI native plugin is not installed."
}

if ((Get-FileHash -LiteralPath $Plugin).Hash -ne
    "70C398DCF8BEA730B664D1E96A535464E3ECB20B7A97DB8500230FC2CF25912D") {
    throw "Installed plugin requires separate upgrade review."
}

foreach ($Letter in "abcdefghijklmnop".ToCharArray()) {

    $Name = "${Letter}10g"
    $Tile = Get-Item -LiteralPath (Join-Path $GlobeDir $Name)

    $ExpectedSize = 129600000

    if ("abcdmnop".Contains([string]$Letter)) {
        $ExpectedSize = 103680000
    }

    if ($Tile.PSIsContainer -or $Tile.Length -ne $ExpectedSize) {
        throw "Invalid GLOBE elevation tile: $Name"
    }
}

$StartInfo = New-Object System.Diagnostics.ProcessStartInfo
$StartInfo.FileName = $JavaExe
$StartInfo.Arguments = "-XshowSettings:properties -version"
$StartInfo.UseShellExecute = $false
$StartInfo.RedirectStandardError = $true
$StartInfo.CreateNoWindow = $true

$Process = [Diagnostics.Process]::Start($StartInfo)

try {
    $Runtime = $Process.StandardError.ReadToEnd()
    $Process.WaitForExit()

    if ($Process.ExitCode -ne 0 -or
        $Runtime -notmatch '(?m)^\s*java\.specification\.version\s*=\s*1\.8\s*$' -or
        $Runtime -notmatch '(?m)^\s*sun\.arch\.data\.model\s*=\s*64\s*$') {
        throw "Validated deployment requires Java 8 x64."
    }
}
finally {
    $Process.Dispose()
}

function Convert-JavaPath {
    param([string]$Path)

    $Path = $Path.Replace('\','/')

    $Parts = foreach ($Character in $Path.ToCharArray()) {

        if ([int]$Character -gt 126 -or [int]$Character -lt 32) {
            '\u{0:X4}' -f [int]$Character
        }
        elseif ($Character -eq ':') {
            '\:'
        }
        else {
            [string]$Character
        }
    }

    return ($Parts -join "")
}

$Temporary = "$InstallDir.staging-$([Guid]::NewGuid().ToString('N'))"

New-Item -ItemType Directory -Path $Temporary |
    Out-Null

try {
    foreach ($Name in @(
        "XHSI-XP12-Community.jar"
        "Launch-XHSI.cmd"
        "Launch-XHSI-Passive.cmd"
    )) {
        Copy-Item -LiteralPath "$PackageRoot\Application\$Name" `
            -Destination $Temporary
    }

    $Properties = @(
        "port=49020"
        "weather.port=48003"
        "aptnav.dir=$(Convert-JavaPath $XPlaneDir)"
        "egpws_database.dir=$(Convert-JavaPath $GlobeDir)"
    )

    $Encoding = [Text.UTF8Encoding]::new($false)

    [IO.File]::WriteAllLines(
        "$Temporary\XHSI.properties",
        [string[]]$Properties,
        $Encoding
    )

    [IO.File]::WriteAllText(
        "$Temporary\java-path.txt",
        $JavaExe + "`r`n",
        $Encoding
    )

    if ((Get-FileHash -LiteralPath "$Temporary\XHSI-XP12-Community.jar").Hash -ne
        "0BD3A364A0A15C68963F8A443710763A4319B1BF281F1373FEFD4391F01CFE15") {
        throw "Installed application integrity failure."
    }

    [IO.Directory]::Move($Temporary,$InstallDir)
}
catch {
    if (Test-Path -LiteralPath $Temporary) {
        Remove-Item -LiteralPath $Temporary -Recurse -Force
    }

    throw
}

Write-Host "PASS: Java 8 x64 runtime."
Write-Host "PASS: Required native plugin."
Write-Host "PASS: All 16 elevation tiles."
Write-Host "PASS: Fresh application installation."
Write-Host "Installed to: $InstallDir"
