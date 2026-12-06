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
## Graphical Windows setup (Beta 2)

The graphical front end is built from tools/installer/Setup.cs and Setup.manifest using the Windows .NET Framework x64 C# compiler and Windows Forms. It invokes the existing installer without changing its component hashes.

From regular Windows PowerShell 5.1, for developers only:

    & ([scriptblock]::Create((Get-Content .\build-setup.ps1 -Raw))) -SourceRoot (Get-Location).Path -OutputExe "C:\Build\Setup.exe"

Place Setup.exe beside Application, Installer, Plugin and the other release package directories. No administrator access or Visual Studio IDE is needed for this build if the .NET Framework compiler is present. The executable is unsigned. The complete front-end source and manifest are included. The existing application and native plugin binaries are unchanged from Beta 1.

## Beta 2.1 correction (December 6, 2026)


The Java application and setup executable were rebuilt from the version-corrected source. Installer integrity pins were updated for the new JAR; the native plugin is unchanged.
