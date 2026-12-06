# XHSI XP12 Community Edition
## Version 1.0 Beta 1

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

### Installation

Extract the entire Windows release ZIP.

Close X-Plane and other XHSI instances.

Open regular Windows PowerShell 5.1 in the extracted
package directory.

Run the following, replacing the example paths with
your actual installation and dependency locations:

    powershell.exe -NoProfile -File ".\Installer\Install-XHSI.ps1" -PackageRoot (Get-Location).Path -InstallDir "C:\XHSI-Community" -XPlaneDir "C:\X-Plane 12" -GlobeDir "C:\GLOBE\all10" -JavaExe "C:\Java\bin\java.exe"

Choose a new application installation directory.

An existing different XHSI native plugin requires
explicit upgrade authorization using -AllowPluginUpgrade.
Preserve the installer rollback information.

Start X-Plane, then launch Launch-XHSI.cmd from the
installed application directory.

Use Launch-XHSI-Passive.cmd when another application
controls weather acquisition.

Do not run competing direct weather consumers.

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