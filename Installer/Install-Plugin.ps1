# 2026-12-07: preserve rollback and interrupted staging files; no native binary change.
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
    [string]$XPlaneDir,

    [ValidateSet("Install","Rollback")]
    [string]$Action = "Install",

    [switch]$AllowUpgrade,

    [string]$TransactionId
)

$ErrorActionPreference = "Stop"

$PackageRoot = [IO.Path]::GetFullPath($PackageRoot)
$XPlaneDir = [IO.Path]::GetFullPath($XPlaneDir)

$ExpectedHash = "70C398DCF8BEA730B664D1E96A535464E3ECB20B7A97DB8500230FC2CF25912D"

if (Get-Process -Name X-Plane -ErrorAction SilentlyContinue) {
    throw "X-Plane must be closed."
}

if (!(Test-Path -LiteralPath "$XPlaneDir\X-Plane.exe" -PathType Leaf)) {
    throw "X-Plane executable not found."
}

$Target = "$XPlaneDir\Resources\plugins\XHSI2_plugin\64\win.xpl"
$BackupRoot = "$XPlaneDir\XHSI-Rollback"

if ($Action -eq "Rollback") {

    if ($TransactionId -notmatch '^[a-fA-F0-9]{32}$') {
        throw "Invalid rollback transaction ID."
    }

    $Transaction = Join-Path $BackupRoot $TransactionId
    $Record = Get-Content -LiteralPath "$Transaction\transaction.json" `
        -Raw | ConvertFrom-Json

    if ($Record.InstalledHash -ne $ExpectedHash) {
        throw "Invalid rollback record."
    }

    if (Test-Path -LiteralPath "$Transaction\rollback-complete.txt") {
        throw "Transaction already rolled back."
    }

    if (!(Test-Path -LiteralPath $Target -PathType Leaf) -or
        (Get-FileHash -LiteralPath $Target).Hash -ne $ExpectedHash) {
        throw "Installed plugin changed; automatic rollback refused."
    }

    if ($Record.HadPrevious) {

        $Backup = "$Transaction\previous.xpl"

        if ((Get-FileHash -LiteralPath $Backup).Hash -ne
            $Record.PreviousHash) {
            throw "Rollback backup integrity failure."
        }

        $Temporary = "$Target.rollback-$TransactionId.tmp"

        Copy-Item -LiteralPath $Backup -Destination $Temporary

        try {
            [IO.File]::Replace(
                $Temporary,
                $Target,
                "$Transaction\replaced-v1.xpl"
            )
        }
        finally {
            if (Test-Path -LiteralPath $Temporary) {
                [IO.File]::Move($Temporary, (Join-Path $Transaction (Split-Path $Temporary -Leaf)))
            }
        }

        if ((Get-FileHash -LiteralPath $Target).Hash -ne
            $Record.PreviousHash) {
            throw "Restored plugin integrity failure."
        }
    }
    else {
        [IO.File]::Move($Target, "$Transaction\rolled-back-new.xpl")
    }

    Set-Content -LiteralPath "$Transaction\rollback-complete.txt" `
        -Value (Get-Date -Format o)

    return [pscustomobject]@{
        Status = "RolledBack"
        TransactionId = $TransactionId
    }
}

$Payload = "$PackageRoot\Plugin\XHSI2_plugin\64\win.xpl"

if ((Get-FileHash -LiteralPath $Payload).Hash -ne $ExpectedHash) {
    throw "Distribution plugin integrity failure."
}

$HadPrevious = Test-Path -LiteralPath $Target -PathType Leaf
$PreviousHash = $null

if ($HadPrevious) {

    $PreviousHash = (Get-FileHash -LiteralPath $Target).Hash

    if ($PreviousHash -eq $ExpectedHash) {
        return [pscustomobject]@{
            Status = "Unchanged"
            TransactionId = $null
        }
    }

    if (!$AllowUpgrade) {
        throw "Different plugin installed; explicit upgrade authorization required."
    }
}

$TransactionId = [Guid]::NewGuid().ToString("N")
$Transaction = Join-Path $BackupRoot $TransactionId

New-Item -ItemType Directory -Path `
    (Split-Path $Target),$Transaction -Force | Out-Null

$Record = [ordered]@{
    TransactionId = $TransactionId
    InstalledHash = $ExpectedHash
    HadPrevious = $HadPrevious
    PreviousHash = $PreviousHash
    Created = (Get-Date -Format o)
}

$Record | ConvertTo-Json |
    Set-Content -LiteralPath "$Transaction\transaction.json" -Encoding UTF8

$Temporary = "$Target.install-$TransactionId.tmp"

Copy-Item -LiteralPath $Payload -Destination $Temporary

try {
    if ((Get-FileHash -LiteralPath $Temporary).Hash -ne $ExpectedHash) {
        throw "Staged plugin integrity failure."
    }

    if ($HadPrevious) {
        [IO.File]::Replace(
            $Temporary,
            $Target,
            "$Transaction\previous.xpl"
        )
    }
    else {
        [IO.File]::Move($Temporary,$Target)
    }
}
finally {
    if (Test-Path -LiteralPath $Temporary) {
        [IO.File]::Move($Temporary, (Join-Path $Transaction (Split-Path $Temporary -Leaf)))
    }
}

if ((Get-FileHash -LiteralPath $Target).Hash -ne $ExpectedHash) {
    throw "Installed plugin integrity failure."
}

if ($HadPrevious) {
    if ((Get-FileHash -LiteralPath "$Transaction\previous.xpl").Hash -ne
        $PreviousHash) {
        throw "Previous plugin backup integrity failure."
    }
}

return [pscustomobject]@{
    Status = "Installed"
    TransactionId = $TransactionId
    BackupDirectory = $Transaction
}
