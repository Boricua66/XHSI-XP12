# XHSI XP12 Community Edition

> **[Beta 4 public beta upgrades • Windows x64 R4 and Linux x64 Rev09](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09)**
> Windows requires RC3 Local or R3 Preview Local and Java 21 x64. Linux requires an existing working installation and graphical Java. Tested on Ubuntu 24.04 LTS. Use the matching platform ZIP and its enclosed README for installation and rollback. The older instructions below apply to earlier releases.

XHSI puts cockpit instruments, navigation maps and weather radar in separate windows. It works with **X-Plane 12** on Windows x64 and Linux x64. This free, open-source edition is based on the original XHSI revision 457 and is independently maintained by Boricua66.

| Platform | Download | Documentation |
|---|---|---|
| Windows x64 | [Download Beta 3](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta3-rc3-ui1) | [User Guide](USER-GUIDE.md) |
| Linux x64 | [Download the Linux installer](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-r2-wx012a-linux-installer)<br>Upgrades an existing XHSI installation. | [Linux instructions](Linux/) |

![XHSI navigation display on the left and the X-Plane 12 cockpit display on the right, both showing weather radar](XHSI-instruments.png)

[Report an XHSI problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml)

## Linux x64

Use the installer to upgrade an existing XHSI installation on one or two computers.  
If the simulator and displays run on separate computers, run the installer on each and skip the other computer's role.  
See the [Linux instructions](Linux/) for installation, source code, build procedures and licensing.

## Windows x64

Run XHSI on the simulator PC, another Windows computer on your home network, or both.

> Windows version 1.0 Beta 3 is a public **beta prerelease**. It supersedes Beta 2.1 as the newer community candidate; previous releases remain available. The Windows graphical installer identifies itself as Setup UI1.

### What's new in Beta 3

- Three graphical installation roles: Local simulator, Remote workstation and Simulator host.
- Separate native weather relay: one host acquires X-Plane RADR and forwards it to enabled local and remote IPv4 destinations.
- Automatic, Manual and Disabled acquisition modes, with persistent host configuration. All standard RC3 launchers receive radar passively.
- Improved Setup: role-specific fields, visible consent controls, explicit replacement confirmation, actionable errors, an installation-success screen and optional shortcuts.
- Verified component integrity and rollback preservation for native plugin replacements.
- Includes the User Guide in Markdown and offline, printable HTML.

Earlier improvements remain: X-Plane 12 navigation data compatibility, modernized native datarefs, terrain display, openly licensed B612 fonts, independently generated instrument artwork, improved CDU readability and resizing, functional stock CDU EXEC annunciator and corrected U-FMC keyboard command assignments.

### Choose the installation that fits your setup

| Role | Where it runs | Requirements |
|---|---|---|
| **Local simulator (application + plugins)** | X-Plane PC with local displays | X-Plane 12, Java 8 x64, compatible VC++ x64 runtime, extracted GLOBE tiles |
| **Remote workstation (application only)** | Second PC/laptop | Java 8 x64; navigation and GLOBE data optional; no local X-Plane installation required |
| **Simulator host (plugins only)** | X-Plane PC with displays elsewhere, or host configuration only | X-Plane 12 and compatible VC++ x64 runtime; no Java or GLOBE required |

All roles use Windows x64. External dependencies are not bundled. Get [Java 8 x64 JRE](https://adoptium.net/temurin/releases/?version=8&os=windows&arch=x64&package=jre), [Microsoft VC++ x64 runtime](https://aka.ms/vc14/vc_redist.x64.exe), and [NOAA GLOBE terrain data](https://www.ngdc.noaa.gov/mgg/topo/globe.html) as applicable.

### Quick start (no PowerShell required)

1. Download the Windows x64 ZIP under **Assets** on the [release page](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta3-rc3-ui1), not GitHub's generated source ZIP. Verify the matching published SHA-256 checksum.
2. Extract the entire ZIP. Close XHSI; also close X-Plane if installing host plugins. Double-click **Setup.exe** in the extracted folder.
3. Choose the appropriate role and complete its fields. For a new host, use Automatic weather unless another product requires the RADR feed. Choose a new application folder, if installing the display.
4. Click **Install XHSI**. Review any plugin replacement prompt. Existing components are preserved for recovery. Confirm the **Installation successful** screen, then click **Finish**.
5. Start X-Plane, load an aircraft and launch XHSI using the new `Launch-XHSI.cmd` or the newly created shortcut if selected. Do not use an old direct-weather shortcut with the new relay.
6. For a remote display, enable its home-network IPv4 address under **Plugins > XHSI > Settings** on the simulator PC (telemetry UDP 49020; weather UDP 48003). Select WX on the navigation display and allow time for weather to render.

The [User Guide](USER-GUIDE.md) provides complete instructions for all roles, dependency setup, remote networking, weather, upgrades and troubleshooting. Open `USER-GUIDE.html` in the extracted package for an offline browser version.

Setup is unsigned and normally runs without elevation. Verify the ZIP's origin and checksum before deciding whether to run it. Do not disable Windows security protections. A new application folder is required; existing application installations and shortcuts are not overwritten. The host plugins require explicit consent for different binary versions, and rollback records are retained under `XHSI-Rollback`. No system-wide execution-policy change is required.

### Weather modes

- **Automatic:** one startup request after the flight loop and load events stabilize (30-second stabilization interval).
- **Manual:** request using **Plugins > XHSI Weather > Request / Resend RADR**.
- **Disabled:** no radar acquisition, including menu requests.
- **Keep existing:** retains a valid setting; new installations default to Automatic.

Use Host Setup with X-Plane closed to change the mode. Weather distribution uses enabled IPv4 unicast destinations, not multicast. Only one program should request RADR at a time. Other products may take the feed; there is no continuous reclaim loop. Keep the network private; do not expose the UDP ports to the internet.

## Validation and known limitations

The application title bar shows Beta 3 RC3 on both platforms.

### Windows x64 testing

Beta 3 passed 10 isolated installer scenarios (all roles, weather settings, consent and rollback). Live acceptance on configured Windows systems verified all three host modes, remote-only and simultaneous local/remote weather, recovery, and plugin unload. The UI1 graphical changes passed an isolated desktop GUI test; application, native plugins, launchers and backend installers are unchanged from the accepted RC3 functional build. Earlier engineering builds passed 115 automated radar/CDU regression checks. Live aircraft validation primarily used the stock Boeing 737-800 in X-Plane 12.4.4.

- Completely fresh simulator/Java environments, all screen resolutions/DPI settings and third-party weather coexistence have not been exhaustively tested.
- A first Manual acquisition attempt did not pass; subsequent visual and log-based retesting passed. Its initial cause was not established.
- Radar depiction is approximate; third-party CDU compatibility is not fully established. Copilot EXEC requires further testing; general stock FMC MSG annunciation is unsupported.
- Earlier engineering tests reported intermittent telemetry interruptions and native shutdown warnings. The final tested weather plugin unloaded normally.

### Linux x64 testing

The application and plugins have been flight-tested on Ubuntu. The installer has undergone isolated Linux validation covering installation, restoration, folder discovery, weather configuration, shortcut management and separate installation roles.

- Weather radar may require selecting **WX > On without standby**.
- Weather return brightness and density may differ from the simulator display.
- Some autoland flight mode annunciations may be absent from the XHSI PFD.
- An independent source rebuild has not been performed.

## Windows source and licenses

Corresponding source and build procedures are included in the distribution's `Source` folder and in this tagged repository. See the tagged repository’s [BUILD.md](https://github.com/Boricua66/XHSI-XP12/blob/v1.0-beta3-rc3-ui1/BUILD.md), [LICENSE](https://github.com/Boricua66/XHSI-XP12/blob/v1.0-beta3-rc3-ui1/LICENSE), [NOTICES.md](https://github.com/Boricua66/XHSI-XP12/blob/v1.0-beta3-rc3-ui1/NOTICES.md) and `LICENSES` for source-building and licensing information. In the ZIP, see `Source/BUILD.md` and `Licenses/`. The accepted native telemetry binary is unchanged. The original [XHSI project](https://sourceforge.net/projects/xhsi/) and contributor attribution are preserved. No third-party endorsement is claimed.

## Support

For help, see the User Guide's troubleshooting section (Windows) or the Linux instructions (Linux), or [report an XHSI problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with a reproducible description and relevant redacted log excerpts.

**For flight simulation only. Not for real-world navigation.**
