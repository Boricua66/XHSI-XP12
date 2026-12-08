# XHSI XP12 Community Edition - role-based deployment, RC3.
# SPDX-License-Identifier: GPL-2.0-or-later
param(
    [Parameter(Mandatory=$true)][string]$PackageRoot,
    [ValidateSet('Local','Remote','Host')][string]$Mode='Local',
    [string]$InstallDir='', [string]$XPlaneDir='', [string]$NavigationDir='',
    [string]$GlobeDir='', [string]$JavaExe='', [switch]$AllowPluginUpgrade,
    [ValidateSet('Preserve','Automatic','Manual','Disabled')][string]$WeatherMode='Preserve'
)
$ErrorActionPreference='Stop'
$PackageRoot=[IO.Path]::GetFullPath($PackageRoot)
$AppScript="$PackageRoot\Installer\Install-Application.ps1"
$PluginScript="$PackageRoot\Installer\Install-Plugin.ps1"
$WeatherScript="$PackageRoot\Installer\Install-Weather.ps1"
$Result=$null; $WeatherResult=$null
if ($Mode -eq 'Remote' -and ($XPlaneDir -or $AllowPluginUpgrade -or $WeatherMode -ne 'Preserve')) { throw 'Remote mode does not accept simulator, weather host or plugin upgrade settings.' }
if ($Mode -eq 'Host' -and ($InstallDir -or $JavaExe -or $NavigationDir -or $GlobeDir)) { throw 'Host mode does not accept application dependencies.' }
if ($Mode -ne 'Host') {
    if (!$InstallDir -or !$JavaExe) { throw 'Choose an application folder and Java runtime.' }
    if (Test-Path -LiteralPath $InstallDir) { throw 'Existing application folders are not overwritten.' }
    if (Get-NetUDPEndpoint | Where-Object { $_.LocalPort -in @(48003,49020) }) { throw 'Close XHSI before installing.' }
    if ((Get-FileHash -LiteralPath $AppScript).Hash -ne 'DA17D253765116932447422C9B83F67BE15A7E27FCE3EAAD24310CF33E795DD7') { throw 'Application installer integrity failure.' }
    if ((Get-FileHash -LiteralPath "$PackageRoot\Application\Launch-XHSI.cmd").Hash -ne '6B3F164C462F55BB4DFC0037112C0597926A0D6F61864AEE5869760D180F0DFF' -or (Get-FileHash -LiteralPath "$PackageRoot\Application\Launch-XHSI-Passive.cmd").Hash -ne 'EA2E601989A9DAC599E22817F6AD8FFC25E8D06C23809483C6E8A58A381A0543') { throw 'Launcher integrity failure.' }
}
if ($Mode -ne 'Remote') {
    if (!$XPlaneDir) { throw 'Choose the local X-Plane folder.' }
    if (Get-Process -Name X-Plane -ErrorAction SilentlyContinue) { throw 'Close X-Plane before installing plugins.' }
    if ((Get-FileHash -LiteralPath $PluginScript).Hash -ne '574F29C9AE1B9C6A7910F80BB3E0EA54F957DB43230590AD2877CD27CD190CE6') { throw 'Telemetry installer integrity failure.' }
    if ((Get-FileHash -LiteralPath $WeatherScript).Hash -ne 'ABCC76D11EB30D5BAB5D2879CE4C4C414891CFD5D7EA76D41A5AAE40AAA71A4E') { throw 'Weather installer integrity failure.' }
    $InstallPlugin=[scriptblock]::Create([IO.File]::ReadAllText($PluginScript))
    $InstallWeather=[scriptblock]::Create([IO.File]::ReadAllText($WeatherScript))
    $PluginParameters=@{PackageRoot=$PackageRoot;XPlaneDir=$XPlaneDir}
}
try {
    if ($Mode -ne 'Remote') {
        $Result=& $InstallPlugin @PluginParameters -AllowUpgrade:$AllowPluginUpgrade
        $WeatherResult=& $InstallWeather @PluginParameters -WeatherMode $WeatherMode -AllowUpgrade:$AllowPluginUpgrade
    }
    if ($Mode -ne 'Host') {
        $InstallApp=[scriptblock]::Create([IO.File]::ReadAllText($AppScript))
        & $InstallApp -PackageRoot $PackageRoot -Mode $Mode -InstallDir $InstallDir -JavaExe $JavaExe -XPlaneDir $XPlaneDir -NavigationDir $NavigationDir -GlobeDir $GlobeDir
    }
} catch {
    $OriginalError=$_.Exception.Message
    $RollbackErrors=@()
    if ($null -ne $WeatherResult -and $WeatherResult.Status -eq 'Installed') {
        try { $R=& $InstallWeather @PluginParameters -Action Rollback -TransactionId $WeatherResult.TransactionId; if ($R.Status -ne 'RolledBack') { throw 'Unexpected weather rollback result.' }; Write-Host 'PASS: Weather rollback.' }
        catch { $RollbackErrors+="Weather rollback failed: $($_.Exception.Message) Transaction: $($WeatherResult.TransactionId)" }
    }
    if ($null -ne $Result -and $Result.Status -eq 'Installed') {
        try { $R=& $InstallPlugin @PluginParameters -Action Rollback -TransactionId $Result.TransactionId; if ($R.Status -ne 'RolledBack') { throw 'Unexpected telemetry rollback result.' }; Write-Host 'PASS: Telemetry rollback.' }
        catch { $RollbackErrors+="Telemetry rollback failed: $($_.Exception.Message) Transaction: $($Result.TransactionId)" }
    }
    if ($RollbackErrors.Count -gt 0) { throw ("Installation failed: $OriginalError. " + ($RollbackErrors -join '; ')) }
    throw "Installation failed: $OriginalError"
}
[pscustomobject]@{Status='Installed';Mode=$Mode;ApplicationDirectory=$InstallDir;PluginStatus=$(if ($null -eq $Result) {'NotRequested'} else {$Result.Status});PluginTransaction=$(if ($null -ne $Result) {$Result.TransactionId});PluginBackupDirectory=$(if ($null -ne $Result) {$Result.BackupDirectory});WeatherStatus=$(if ($null -eq $WeatherResult) {'NotRequested'} else {$WeatherResult.Status});WeatherMode=$(if ($null -ne $WeatherResult) {$WeatherResult.Mode});WeatherTransaction=$(if ($null -ne $WeatherResult) {$WeatherResult.TransactionId});WeatherBackupDirectory=$(if ($null -ne $WeatherResult) {$WeatherResult.BackupDirectory})}