# XHSI XP12 Community Edition
# XP12 modernization project: Boricua66
# Added during XHSI XP12 development.
# Last recorded development change: 2026-12-05.
# Existing copyright and license notices are preserved.
# SPDX-License-Identifier: GPL-2.0-or-later

param(
    [Parameter(Mandatory=$true)]
    [string]$SourceRoot,

    [Parameter(Mandatory=$true)]
    [string]$SdkRoot,

    [Parameter(Mandatory=$true)]
    [string]$OutputDirectory
)

$ErrorActionPreference = "Stop"

$Source = Join-Path $SourceRoot "XHSI_plugin"
$SDK = [IO.Path]::GetFullPath($SdkRoot)
$Build = [IO.Path]::GetFullPath($OutputDirectory)

if ($env:VSCMD_ARG_TGT_ARCH -ne "x64") {
    throw "Initialize the MSVC x64 environment first."
}

Get-Command cl.exe,link.exe -ErrorAction Stop | Out-Null

New-Item -ItemType Directory -Path $Build -Force | Out-Null

$Options = @(
    "/nologo"
    "/c"
    "/W3"
    "/MD"
    "/DIBM=1"
    "/DAPL=0"
    "/DLIN=0"
    "/DXPLM200"
    "/DXPLM210"
    "/DXPLM300"
    "/DXPLM301"
    "/D_CRT_SECURE_NO_WARNINGS"
    "/FIwinsock2.h"
    "/I$SDK\CHeaders\XPLM"
    "/I$SDK\CHeaders\Widgets"
    "/I$Source"
)

$Files = @(Get-ChildItem "$Source\*" -File -Include *.c,*.cpp)

Push-Location $Build

try {
    & cl.exe @Options @($Files.FullName)

    if ($LASTEXITCODE -ne 0) {
        throw "Compilation failed."
    }

    $Objects = @($Files | ForEach-Object {
        "$Build\$($_.BaseName).obj"
    })

    & link.exe /NOLOGO /DLL /MACHINE:X64 "/OUT:$Build\win.xpl" "/LIBPATH:$SDK\Libraries\Win" @Objects XPLM_64.lib XPWidgets_64.lib Ws2_32.lib User32.lib

    if ($LASTEXITCODE -ne 0) {
        throw "Linking failed."
    }

    Get-FileHash "$Build\win.xpl" -Algorithm SHA256

    Write-Host "Native build completed successfully." -ForegroundColor Green
}
finally {
    Pop-Location
}
