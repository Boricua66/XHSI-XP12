# XHSI XP12 Community Edition - role-based application installation, 2026-12-07.
# SPDX-License-Identifier: GPL-2.0-or-later
# Adapted from the Beta 2.1 application installer; original project attribution retained.
param(
    [Parameter(Mandatory=$true)][string]$PackageRoot,
    [Parameter(Mandatory=$true)][string]$InstallDir,
    [Parameter(Mandatory=$true)][string]$JavaExe,
    [ValidateSet('Local','Remote')][string]$Mode = 'Local',
    [string]$XPlaneDir = '', [string]$NavigationDir = '', [string]$GlobeDir = ''
)
$ErrorActionPreference = 'Stop'
$PackageRoot = [IO.Path]::GetFullPath($PackageRoot)
$InstallDir = [IO.Path]::GetFullPath($InstallDir)
$JavaExe = [IO.Path]::GetFullPath($JavaExe)
if (Test-Path -LiteralPath $InstallDir) { throw 'Installation destination already exists.' }
if (($InstallDir + '\').StartsWith($PackageRoot.TrimEnd('\') + '\',[StringComparison]::OrdinalIgnoreCase)) { throw 'Select an application folder outside the extracted package.' }
if (!(Test-Path -LiteralPath $JavaExe -PathType Leaf) -or [IO.Path]::GetFileName($JavaExe) -ine 'java.exe') { throw 'Select Java 8 x64 java.exe.' }
if ($JavaExe -match '[^\x20-\x7E]') { throw 'Java runtime path must use ASCII characters.' }
$Jar = "$PackageRoot\Application\XHSI-XP12-Community.jar"
if ((Get-FileHash -LiteralPath $Jar).Hash -ne 'F89BAC2D76E27493D50242026AE06685E030DED9FF3F1389318796BF25E007D7') { throw 'Application payload integrity failure.' }
if ($Mode -eq 'Local') {
    if (!$XPlaneDir) { throw 'Local installation requires X-Plane.' }
    $XPlaneDir = [IO.Path]::GetFullPath($XPlaneDir)
    if (!(Test-Path -LiteralPath "$XPlaneDir\X-Plane.exe" -PathType Leaf)) { throw 'X-Plane executable not found.' }
    if (($InstallDir + '\').StartsWith($XPlaneDir.TrimEnd('\')+'\Resources\plugins\',[StringComparison]::OrdinalIgnoreCase)) { throw 'Install the application outside the plugin folder.' }
    if ((Get-FileHash -LiteralPath "$XPlaneDir\Resources\plugins\XHSI2_plugin\64\win.xpl").Hash -ne '70C398DCF8BEA730B664D1E96A535464E3ECB20B7A97DB8500230FC2CF25912D') { throw 'Required native plugin not installed.' }
    $NavigationDir = $XPlaneDir
    if (!$GlobeDir) { throw 'Local installation requires extracted GLOBE data.' }
} else {
    if ($XPlaneDir) { throw 'Remote installation must not receive a local simulator path.' }
    if ($NavigationDir) {
        $NavigationDir = [IO.Path]::GetFullPath($NavigationDir)
        foreach ($Name in @('earth_nav.dat','earth_fix.dat','earth_awy.dat')) {
            $Found = @(@($Name,"Resources\default data\$Name","Custom Data\$Name") | Where-Object { Test-Path -LiteralPath (Join-Path $NavigationDir $_) -PathType Leaf })
            if ($Found.Count -eq 0) { throw "Navigation file missing: $Name" }
        }
        $Found = @(@('apt.dat','Global Scenery\Global Airports\Earth nav data\apt.dat','Resources\default scenery\default apt dat\Earth nav data\apt.dat') | Where-Object { Test-Path -LiteralPath (Join-Path $NavigationDir $_) -PathType Leaf })
        if ($Found.Count -eq 0) { throw 'Navigation file missing: apt.dat' }
    }
}
if ($GlobeDir) {
    $GlobeDir = [IO.Path]::GetFullPath($GlobeDir)
    foreach ($Letter in 'abcdefghijklmnop'.ToCharArray()) {
        $Tile = Get-Item -LiteralPath (Join-Path $GlobeDir "${Letter}10g")
        $Size = if ('abcdmnop'.Contains([string]$Letter)) { 103680000 } else { 129600000 }
        if ($Tile.PSIsContainer -or $Tile.Length -ne $Size) { throw "Invalid GLOBE tile: ${Letter}10g" }
    }
}
$SI = New-Object Diagnostics.ProcessStartInfo
$SI.FileName = $JavaExe; $SI.Arguments = '-XshowSettings:properties -version'; $SI.UseShellExecute=$false; $SI.RedirectStandardError=$true; $SI.CreateNoWindow=$true
$Process = [Diagnostics.Process]::Start($SI)
try {
    $Runtime = $Process.StandardError.ReadToEnd(); $Process.WaitForExit()
    if ($Process.ExitCode -ne 0 -or $Runtime -notmatch '(?m)^\s*java\.specification\.version\s*=\s*1\.8\s*$' -or $Runtime -notmatch '(?m)^\s*sun\.arch\.data\.model\s*=\s*64\s*$') { throw 'Java 8 x64 is required.' }
} finally { $Process.Dispose() }
function Convert-JavaPath([string]$Path) {
    if (!$Path) { return '.' }
    $Parts = foreach ($C in $Path.Replace('\','/').ToCharArray()) {
        if ([int]$C -gt 126 -or [int]$C -lt 32) { '\u{0:X4}' -f [int]$C }
        elseif ($C -eq ':') { '\:' } else { [string]$C }
    }
    return ($Parts -join '')
}
$Parent = Split-Path $InstallDir -Parent
if (!$Parent) { throw 'Choose an application subfolder, not a drive root.' }
[IO.Directory]::CreateDirectory($Parent) | Out-Null
$Stage = "$InstallDir.staging-$([Guid]::NewGuid().ToString('N'))"
[IO.Directory]::CreateDirectory($Stage) | Out-Null
foreach ($Name in @('XHSI-XP12-Community.jar','Launch-XHSI.cmd','Launch-XHSI-Passive.cmd')) {
    [IO.File]::Copy((Join-Path "$PackageRoot\Application" $Name),(Join-Path $Stage $Name),$false)
}
$Properties = @('port=49020','weather.port=48003','multicast.enable=false',"aptnav.dir=$(Convert-JavaPath $NavigationDir)","egpws_database.dir=$(Convert-JavaPath $GlobeDir)")
$Utf8 = New-Object Text.UTF8Encoding($false)
[IO.File]::WriteAllLines("$Stage\XHSI.properties",[string[]]$Properties,$Utf8)
[IO.File]::WriteAllText("$Stage\java-path.txt",$JavaExe+"`r`n",$Utf8)
[IO.File]::WriteAllText("$Stage\connection-mode.txt",$Mode+"`r`n",$Utf8)
if ((Get-FileHash -LiteralPath "$Stage\XHSI-XP12-Community.jar").Hash -ne 'F89BAC2D76E27493D50242026AE06685E030DED9FF3F1389318796BF25E007D7') { throw 'Installed application integrity failure. Staging retained.' }
[IO.Directory]::Move($Stage,$InstallDir)
Write-Host "PASS: $Mode application installed: $InstallDir"
if (!$NavigationDir) { Write-Host 'NOTE: Navigation database not configured; navigation overlays are limited.' }
if (!$GlobeDir) { Write-Host 'NOTE: Terrain database not configured; terrain display is unavailable.' }
if ($Mode -eq 'Remote') { Write-Host 'PASS: No local simulator or plugin accessed. Default launcher uses passive weather.' }