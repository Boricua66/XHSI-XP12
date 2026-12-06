# XHSI XP12 Community Edition
## Version 1.0 Beta 2.1

An independent modernization of XHSI revision 457
for X-Plane 12, maintained by Boricua66.

Free and open-source flight simulation software.

### Improvements

- X-Plane 12 navigation database compatibility.
- Modernized native simulator datarefs.
- Direct X-Plane 12 weather radar acquisition.
- Terrain display support.
- Openly licensed B612 fonts.
- Independently generated instrument artwork.
- Improved CDU readability and resizing.
- Functional stock CDU EXEC annunciator.
- Corrected U-FMC keyboard command assignments.

### Requirements

- Windows x64.
- Existing X-Plane 12 installation.
- Java 8 x64.
- Compatible Microsoft Visual C++ x64 runtime.
- NOAA GLOBE elevation tiles for terrain display.

External dependencies are not bundled.

NOAA elevation data:
https://www.ngdc.noaa.gov/mgg/topo/globe.html

Java:
https://adoptium.net/temurin/releases/

Microsoft runtime:
https://aka.ms/vc14/vc_redist.x64.exe

Oracle Java 8 was used for live acceptance.
Other Java distributions have not been independently
live-tested by this project.

### Installation (no PowerShell commands required)

1. Download the Windows x64 release ZIP from the GitHub Releases page.
2. Extract the entire ZIP into a folder. Do not run Setup.exe from inside the ZIP.
3. Close X-Plane and other XHSI instances.
4. Double-click **Setup.exe** in the extracted folder.
5. Select the X-Plane 12 folder, a new XHSI application folder, Java 8 x64 and the extracted GLOBE elevation-data folder. The wizard searches for Java and common simulator locations and includes dependency download links.
6. Click **Install XHSI**. An existing different native plugin requires explicit upgrade consent. Retain the rollback information shown in the setup log.
7. Start X-Plane, then launch XHSI from its desktop shortcut or installed folder. The passive launcher is also available in the installed folder.

The existing verified installer performs dependency checks, integrity checks and deployment behind the graphical interface. No system-wide execution-policy change is required. Use a writable X-Plane directory and a new application folder. Setup does not automatically install Java, the Microsoft runtime or GLOBE data; download and extract these separately if needed. Select the folder containing a10g through p10g directly, not the ZIP itself.

Setup.exe is unsigned. Windows may display an unknown-publisher or reputation warning. Verify that the package came from the project's GitHub release and matches the published SHA-256 checksum before deciding whether to run it.

The advanced PowerShell installer is retained in the Installer folder for developers and troubleshooting. Regular users do not need it. Setup logs are available through the wizard's View setup log button after an installation attempt.

### Validation and known limitations

The engineering candidate passed 12 live acceptance checks.
The release-source build passed 115 automated regression
checks, including 82 radar and 33 CDU checks.

Live validation primarily used the default Boeing 737-800
in X-Plane 12.4.4.

Third-party CDU compatibility is not fully established.
Copilot EXEC activation requires additional live testing.
General stock FMC MSG annunciation remains unsupported.
Radar depiction is approximate.
Remote direct weather acquisition remains unvalidated.
Intermittent telemetry interruptions and native shutdown
warnings were observed during engineering testing.

This is a beta release, not a defect-free production claim.

### License and source

See LICENSE, NOTICES.md and LICENSES in the corresponding
source archive.

Original XHSI contributor attribution is preserved.

https://sourceforge.net/projects/xhsi/

For flight simulation only.
Not for real-world navigation.

### Beta 2.1 correction (December 6, 2026)


Corrects the application window title, About dialog, startup version text and graphical setup identification to match the public release. No avionics or native plugin functionality changed. This release supersedes Beta 2.
