# Building XHSI XP12 Community Edition

Java: JDK 21 targeting Java 8.
Native: MSVC x64, Windows SDK, X-Plane SDK 4.3.0.

Open Windows PowerShell in the source directory.

Java build:

    & ([scriptblock]::Create((Get-Content .\build-java.ps1 -Raw))) -SourceRoot (Get-Location).Path -OutputJar "C:\Build\XHSI-XP12-Community.jar"

Native build, from an initialized MSVC x64 environment:

    & ([scriptblock]::Create((Get-Content .\build-native.ps1 -Raw))) -SourceRoot (Get-Location).Path -SdkRoot "C:\XPSDK\SDK" -OutputDirectory "C:\Build\Native"

Create the Java output parent directory first.

The distributed native binary is the live-tested
Candidate 5 build. The corresponding native source
has subsequently received licensing comments only.

A rebuilt native binary may have a different file hash.

The tests and original artwork generators are retained.
Historical private radar capture fixtures are not bundled.

See LICENSE, NOTICES.md and LICENSES.