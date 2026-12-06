# 2026-12-06: refreshed Beta 2.1 application integrity pins.
# 2026-12-06: refreshed beta component integrity pins.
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
    [string]$JavaExe,

    [switch]$AllowPluginUpgrade
)

$ErrorActionPreference = "Stop"

$PackageRoot = [IO.Path]::GetFullPath($PackageRoot)
$InstallDir = [IO.Path]::GetFullPath($InstallDir)
$XPlaneDir = [IO.Path]::GetFullPath($XPlaneDir)

if (Get-Process -Name X-Plane -ErrorAction SilentlyContinue) {
    throw "X-Plane must be closed."
}

if (Get-NetUDPEndpoint | Where-Object {
    $_.LocalPort -in @(48003,49020)
}) {
    throw "Close XHSI before installation."
}

if (Test-Path -LiteralPath $InstallDir) {
    throw "Installation destination already exists."
}

$PluginRoot = "$XPlaneDir\Resources\plugins\"

if (($InstallDir + "\").StartsWith(
    $PluginRoot,[StringComparison]::OrdinalIgnoreCase
)) {
    throw "Application must be installed outside the plugin directory."
}

$PluginScript = "$PackageRoot\Installer\Install-Plugin.ps1"
$AppScript = "$PackageRoot\Installer\Install-Application.ps1"

$Expected = @{
    $PluginScript = "0932383F8F472E9447499AF4E7CA1743B19A3382B0B9E079F5D7FFB1D0C87ECA"
    $AppScript = "7C68E99CBE323184A0280D6CC59AB750286847366DC10480546D7D53949B0F48"
}

foreach ($Path in $Expected.Keys) {
    if ((Get-FileHash -LiteralPath $Path).Hash -ne
        $Expected[$Path]) {
        throw "Installer component integrity failure: $Path"
    }
}

$InstallPlugin = [scriptblock]::Create(
    [IO.File]::ReadAllText($PluginScript)
)

$InstallApplication = [scriptblock]::Create(
    [IO.File]::ReadAllText($AppScript)
)

$PluginParameters = @{
    PackageRoot = $PackageRoot
    XPlaneDir = $XPlaneDir
}

$Result = & $InstallPlugin @PluginParameters `
    -AllowUpgrade:$AllowPluginUpgrade

try {
    & $InstallApplication `
        -PackageRoot $PackageRoot `
        -InstallDir $InstallDir `
        -XPlaneDir $XPlaneDir `
        -GlobeDir $GlobeDir `
        -JavaExe $JavaExe
}
catch {
    $OriginalError = $_.Exception.Message

    if ($Result.Status -eq "Installed") {
        try {
            $Rollback = & $InstallPlugin @PluginParameters `
                -Action Rollback `
                -TransactionId $Result.TransactionId

            if ($Rollback.Status -ne "RolledBack") {
                throw "Unexpected rollback result."
            }

            Write-Host "PASS: Failed installation rolled back."
        }
        catch {
            throw (
                "Application installation failed: $OriginalError. " +
                "Automatic plugin rollback failed: " +
                $_.Exception.Message +
                ". Transaction: " + $Result.TransactionId
            )
        }
    }

    throw "Application installation failed: $OriginalError"
}

return [pscustomobject]@{
    Status = "Installed"
    ApplicationDirectory = $InstallDir
    PluginStatus = $Result.Status
    PluginTransaction = $Result.TransactionId
    PluginBackupDirectory = $Result.BackupDirectory
}
