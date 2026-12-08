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


## Beta 3 RC2
Build Java and Setup.exe using the documented tools. The role-aware installer pins must match the rebuilt JAR and component scripts. Preserve the accepted native plugin hash. The candidate build verifies Java disassembly equivalence apart from version text, tests Local, Remote and Host deployment roles in isolated paths, and packages corresponding source. Remote live acceptance was pending at RC2; RC3 acceptance subsequently passed on configured test systems.

## Beta 3 RC3

The weather plugin is separately compiled from WeatherPlugin/xhsi_weather.c using MSVC x64 and X-Plane SDK 4.3.0. Example from cmd.exe in the extracted source root (create a new output directory first):

    WeatherPlugin\build-weather.cmd "C:\Path\To\vcvars64.bat" "C:\XPSDK\SDK" "%CD%\WeatherPlugin\xhsi_weather.c" "C:\Build\Weather"

Place its win.xpl in Plugin/xhsi-weather/64/ in the distribution. The installer creates the host mode file in that plugin directory. Update the weather payload hash in Install-Weather.ps1, the rebuilt JAR hash in Install-Application.ps1, all component/launcher pins in Install-XHSI.ps1, and the distribution SHA256SUMS.txt when rebuilding. Include matching source, existing license files and notices. The main telemetry plugin binary is the previously accepted unchanged build. No third-party runtime is bundled. RC3 functional acceptance and UI1 isolated graphical acceptance completed on December 8, 2026.

## Setup UI1
Build Setup.exe with the existing build-setup.ps1. Setup assembly/file version 1.0.3.4 identifies this UI-only revision; the application remains RC3. Reuse the accepted binary payloads and unchanged installer scripts. Regenerate the source archive and package checksums. UI1 graphical acceptance completed on December 8, 2026; the public beta distribution uses the accepted UI1 Setup executable.


## Public Beta 3 distribution (2026-12-08)

The public package adds the user guide and release notes and updates the public README/build documentation. All application and plugin binaries, Setup.exe, launchers and backend installers are copied unchanged from the accepted RC3 UI1 package. The public ZIP and source archive have new checksums because their documentation changed. Verify the published ZIP checksum and the included SHA256SUMS.txt. The tag contains the same corresponding source files as the embedded source archive. Do not rebuild the binaries merely to reproduce this documentation refresh.
