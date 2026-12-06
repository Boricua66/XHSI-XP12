# XHSI XP12 Community Edition - GUI setup build, added 2026-12-06.
# SPDX-License-Identifier: GPL-2.0-or-later
param(
    [Parameter(Mandatory=$true)][string]$SourceRoot,
    [Parameter(Mandatory=$true)][string]$OutputExe
)
$ErrorActionPreference = 'Stop'
$SourceRoot = [IO.Path]::GetFullPath($SourceRoot)
$OutputExe = [IO.Path]::GetFullPath($OutputExe)
if (Test-Path -LiteralPath $OutputExe) { throw 'Setup output already exists.' }
$Compiler = Join-Path $env:WINDIR 'Microsoft.NET\Framework64\v4.0.30319\csc.exe'
if (!(Test-Path -LiteralPath $Compiler -PathType Leaf)) { throw 'Windows .NET Framework x64 C# compiler not found.' }
$Parent = Split-Path $OutputExe -Parent
New-Item -ItemType Directory -Path $Parent -Force | Out-Null
$Temp = Join-Path ([IO.Path]::GetTempPath()) ('XHSI-SetupBuild-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $Temp | Out-Null
$CompilerArgs = @(
    '/nologo','/target:winexe','/platform:x64','/optimize+',
    '/reference:System.dll','/reference:System.Core.dll',
    '/reference:System.Windows.Forms.dll','/reference:System.Drawing.dll',
    ('/win32manifest:"' + "$SourceRoot\tools\installer\Setup.manifest" + '"'),
    ('/out:"' + $OutputExe + '"'),
    ('"' + "$SourceRoot\tools\installer\Setup.cs" + '"')
)
$P = Start-Process -FilePath $Compiler -ArgumentList $CompilerArgs -WorkingDirectory $SourceRoot -Wait -PassThru -RedirectStandardOutput "$Temp\stdout.txt" -RedirectStandardError "$Temp\stderr.txt"
Get-Content -LiteralPath "$Temp\stdout.txt" | Out-Host
Get-Content -LiteralPath "$Temp\stderr.txt" | Out-Host
if ($null -eq $P.ExitCode -or $P.ExitCode -ne 0 -or !(Test-Path -LiteralPath $OutputExe -PathType Leaf)) {
    throw "Graphical installer compilation failed. Compiler logs: $Temp"
}
Remove-Item -LiteralPath $Temp -Recurse -Force
Write-Host "PASS: Graphical Setup.exe built: $OutputExe"