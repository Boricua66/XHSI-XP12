# XHSI XP12 Community Edition
# XP12 modernization project: Boricua66
# Added during XHSI XP12 development.
# Last recorded development change: 2026-11-30.
# Existing copyright and license notices are preserved.
# SPDX-License-Identifier: GPL-2.0-or-later

param(
    [Parameter(Mandatory=$true)]
    [string]$SourceRoot,

    [Parameter(Mandatory=$true)]
    [string]$OutputJar
)

$ErrorActionPreference = "Stop"

$SourceRoot = [IO.Path]::GetFullPath($SourceRoot)
$OutputJar = [IO.Path]::GetFullPath($OutputJar)

if (Test-Path -LiteralPath $OutputJar) {
    throw "Output JAR already exists."
}

$Src = Join-Path $SourceRoot "XHSI_app\src"
$Manifest = Join-Path $SourceRoot "java-resources.txt"

$Work = Join-Path (Split-Path $OutputJar) `
    "JavaBuild-$([Guid]::NewGuid().ToString('N'))"

$Classes = "$Work\classes"
$Empty = "$Work\empty"

New-Item -ItemType Directory `
    -Path $Classes,$Empty -Force | Out-Null

$Sources = @(
    Get-ChildItem -LiteralPath $Src `
        -Recurse -File -Filter "*.java" |
        Sort-Object FullName
)

$Arguments = @(
    "--release"
    "8"
    "-Xlint:-options"
    "-encoding"
    "UTF-8"
    "-classpath"
    ('"' + $Empty.Replace('\','/') + '"')
    "-sourcepath"
    ('"' + $Src.Replace('\','/') + '"')
    "-d"
    ('"' + $Classes.Replace('\','/') + '"')
)

foreach ($File in $Sources) {
    $Arguments += '"' +
        $File.FullName.Replace('\','/') + '"'
}

$ArgsFile = "$Work\javac-arguments.txt"

[IO.File]::WriteAllLines(
    $ArgsFile,
    [string[]]$Arguments,
    [Text.UTF8Encoding]::new($false)
)

$Javac = (Get-Command javac.exe).Source

$Process = Start-Process `
    -FilePath $Javac `
    -ArgumentList ('"@' + $ArgsFile + '"') `
    -RedirectStandardOutput "$Work\compile-out.log" `
    -RedirectStandardError "$Work\compile-err.log" `
    -Wait -PassThru

Get-Content -LiteralPath "$Work\compile-err.log"

if ($Process.ExitCode -ne 0) {
    throw "Source compilation failed."
}

$Compiled = @(
    Get-ChildItem -LiteralPath $Classes `
        -Recurse -File -Filter "*.class"
)

if ($Compiled.Count -eq 0) {
    throw "No compiled classes."
}

foreach ($Class in $Compiled) {

    $Bytes = [IO.File]::ReadAllBytes($Class.FullName)

    if (([int]$Bytes[6] * 256 +
         [int]$Bytes[7]) -ne 52) {
        throw "Java 8 bytecode compatibility failure."
    }
}

$Resources = @(Get-Content -LiteralPath $Manifest)

foreach ($Name in $Resources) {

    if ([IO.Path]::IsPathRooted($Name) -or
        $Name -match '(^|/)\.\.(/|$)') {
        throw "Invalid resource path: $Name"
    }

    $Destination = Join-Path $Classes $Name

    New-Item -ItemType Directory `
        -Path (Split-Path $Destination) `
        -Force | Out-Null

    Copy-Item -LiteralPath (Join-Path $Src $Name) `
        -Destination $Destination
}

jar cfe $OutputJar net.sourceforge.xhsi.XHSI `
    -C $Classes .

if ($LASTEXITCODE -ne 0) {
    throw "JAR packaging failed."
}

Write-Host "Java source files: $($Sources.Count)"
Write-Host "Java classes: $($Compiled.Count)"
Write-Host "Application resources: $($Resources.Count)"
Write-Host "Source-only build: $OutputJar"
