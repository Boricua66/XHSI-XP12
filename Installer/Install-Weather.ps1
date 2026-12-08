# XHSI XP12 Community Edition - independent weather plugin deployment.
# SPDX-License-Identifier: GPL-2.0-or-later
param(
    [Parameter(Mandatory=$true)][string]$PackageRoot,
    [Parameter(Mandatory=$true)][string]$XPlaneDir,
    [ValidateSet('Install','Rollback')][string]$Action='Install',
    [ValidateSet('Preserve','Automatic','Manual','Disabled')][string]$WeatherMode='Preserve',
    [switch]$AllowUpgrade, [string]$TransactionId
)
$ErrorActionPreference='Stop'
$PackageRoot=[IO.Path]::GetFullPath($PackageRoot)
$XPlaneDir=[IO.Path]::GetFullPath($XPlaneDir)
$ExpectedHash='C74B02659538157E38D04735C2A0571951ECCDC0D67D3B458D242751F07D8550'
$Target=Join-Path $XPlaneDir 'Resources\plugins\xhsi-weather'
$BackupRoot=Join-Path $XPlaneDir 'XHSI-Rollback'
$Payload=Join-Path $PackageRoot 'Plugin\xhsi-weather\64\win.xpl'
function Hash([string]$Path) { (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash }
function Assert-Layout([string]$Path) {
    $Item=Get-Item -LiteralPath $Path -Force
    if (!$Item.PSIsContainer -or ($Item.Attributes -band [IO.FileAttributes]::ReparsePoint)) { throw "Unexpected weather plugin directory: $Path" }
    foreach ($Child in Get-ChildItem -LiteralPath $Path -Force) {
        if ($Child.Attributes -band [IO.FileAttributes]::ReparsePoint) { throw 'Weather plugin reparse point requires review.' }
        if ($Child.Name -eq '64' -and $Child.PSIsContainer) {
            foreach ($File in Get-ChildItem -LiteralPath $Child.FullName -Force) {
                if ($File.Name -ne 'win.xpl' -or $File.PSIsContainer -or ($File.Attributes -band [IO.FileAttributes]::ReparsePoint)) { throw "Unexpected weather plugin file: $($File.FullName)" }
            }
        } elseif ($Child.Name -ne 'mode.txt' -or $Child.PSIsContainer) { throw "Unexpected weather plugin entry: $($Child.FullName)" }
    }
    if (!(Test-Path -LiteralPath "$Path\64\win.xpl" -PathType Leaf)) { throw 'Weather plugin directory is incomplete; review required.' }
}
function Read-Mode([string]$Path) {
    if (Test-Path -LiteralPath "$Path\mode.txt" -PathType Leaf) { return [IO.File]::ReadAllText("$Path\mode.txt").Trim() }
    return ''
}
function Mode-Hash([string]$Path) {
    if (Test-Path -LiteralPath "$Path\mode.txt" -PathType Leaf) { return (Hash "$Path\mode.txt") }
    return ''
}
function Assert-State([string]$Path,[string]$BinaryHash,[string]$ModeHash) {
    Assert-Layout $Path
    if ((Hash "$Path\64\win.xpl") -ne $BinaryHash -or (Mode-Hash $Path) -ne $ModeHash) { throw "Weather plugin state changed: $Path" }
}
if (Get-Process -Name X-Plane -ErrorAction SilentlyContinue) { throw 'X-Plane must be closed.' }
if (!(Test-Path -LiteralPath "$XPlaneDir\X-Plane.exe" -PathType Leaf)) { throw 'X-Plane executable not found.' }
if (!(Test-Path -LiteralPath "$XPlaneDir\Resources\plugins" -PathType Container)) { throw 'X-Plane plugin directory not found.' }
if ($Action -eq 'Rollback') {
    if ($TransactionId -notmatch '^[a-fA-F0-9]{32}$') { throw 'Invalid weather rollback ID.' }
    $Transaction=Join-Path $BackupRoot "Weather-$TransactionId"
    $Record=[IO.File]::ReadAllText("$Transaction\transaction.json") | ConvertFrom-Json
    if ($Record.TransactionId -ne $TransactionId -or $Record.InstalledHash -ne $ExpectedHash -or $Record.Target -ne $Target) { throw 'Invalid weather rollback record.' }
    if (Test-Path -LiteralPath "$Transaction\rollback-complete.txt") { throw 'Weather transaction already rolled back.' }
    Assert-State $Target $ExpectedHash $Record.InstalledModeHash
    $Previous=Join-Path $Transaction 'previous'
    if ($Record.HadPrevious) { Assert-State $Previous $Record.PreviousHash $Record.PreviousModeHash }
    $Displaced=Join-Path $Transaction 'rolled-back-candidate'
    [IO.Directory]::Move($Target,$Displaced)
    try {
        if ($Record.HadPrevious) { [IO.Directory]::Move($Previous,$Target) }
    } catch {
        if (!(Test-Path -LiteralPath $Target)) { [IO.Directory]::Move($Displaced,$Target) }
        throw
    }
    [IO.File]::WriteAllText("$Transaction\rollback-complete.txt",(Get-Date -Format o))
    return [pscustomobject]@{Status='RolledBack';TransactionId=$TransactionId}
}
if ((Hash $Payload) -ne $ExpectedHash) { throw 'Weather payload integrity failure.' }
$HadPrevious=Test-Path -LiteralPath $Target
$PreviousHash=''; $PreviousModeHash=''; $PreviousMode=''
if ($HadPrevious) {
    Assert-Layout $Target
    $PreviousHash=Hash "$Target\64\win.xpl"
    $PreviousModeHash=Mode-Hash $Target
    $PreviousMode=Read-Mode $Target
    if ($PreviousHash -ne $ExpectedHash -and !$AllowUpgrade) { throw 'Different weather plugin installed; explicit replacement consent required.' }
}
$Selected=$WeatherMode
if ($Selected -eq 'Preserve') {
    if ($PreviousModeHash) {
        if ($PreviousMode -cnotin @('Automatic','Manual','Disabled')) { throw 'Existing weather mode is invalid. Select an explicit mode in Setup.' }
        $Selected=$PreviousMode
    } else { $Selected='Automatic' }
}
# Canonical spelling for the native mode parser even for case-insensitive PS inputs.
$Selected=switch ($Selected) { 'Automatic' {'Automatic'} 'Manual' {'Manual'} 'Disabled' {'Disabled'} }
if ($HadPrevious -and $PreviousHash -eq $ExpectedHash -and $PreviousMode -ceq $Selected -and [Text.Encoding]::ASCII.GetString([IO.File]::ReadAllBytes("$Target\mode.txt")) -ceq ($Selected+"`r`n")) {
    return [pscustomobject]@{Status='Unchanged';Mode=$Selected;TransactionId=$null;BackupDirectory=$null}
}
$TransactionId=[Guid]::NewGuid().ToString('N')
$Transaction=Join-Path $BackupRoot "Weather-$TransactionId"
$Stage=Join-Path $Transaction 'staged'
$Previous=Join-Path $Transaction 'previous'
if (Test-Path -LiteralPath $Transaction) { throw 'Weather transaction directory already exists.' }
[IO.Directory]::CreateDirectory("$Stage\64") | Out-Null
[IO.File]::Copy($Payload,"$Stage\64\win.xpl",$false)
[IO.File]::WriteAllText("$Stage\mode.txt",$Selected+"`r`n",[Text.Encoding]::ASCII)
$NewModeHash=Mode-Hash $Stage
Assert-State $Stage $ExpectedHash $NewModeHash
$Record=[ordered]@{TransactionId=$TransactionId;Target=$Target;HadPrevious=$HadPrevious;PreviousHash=$PreviousHash;PreviousModeHash=$PreviousModeHash;InstalledHash=$ExpectedHash;InstalledModeHash=$NewModeHash;Mode=$Selected;Created=(Get-Date -Format o)}
[IO.File]::WriteAllText("$Transaction\transaction.json",($Record | ConvertTo-Json))
$NewActive=$false
try {
    if ($HadPrevious) {
        Assert-State $Target $PreviousHash $PreviousModeHash
        [IO.Directory]::Move($Target,$Previous)
        Assert-State $Previous $PreviousHash $PreviousModeHash
    }
    [IO.Directory]::Move($Stage,$Target)
    $NewActive=$true
    Assert-State $Target $ExpectedHash $NewModeHash
} catch {
    if ($NewActive -and (Test-Path -LiteralPath $Target)) { [IO.Directory]::Move($Target,(Join-Path $Transaction 'failed-candidate')) }
    if ($HadPrevious -and (Test-Path -LiteralPath $Previous) -and !(Test-Path -LiteralPath $Target)) { [IO.Directory]::Move($Previous,$Target) }
    throw
}
return [pscustomobject]@{Status='Installed';Mode=$Selected;TransactionId=$TransactionId;BackupDirectory=$Transaction}