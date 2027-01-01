# XHSI XP12 Community Edition — User Guide

> **[Beta 4 public beta upgrades • Windows x64 R4 and Linux x64 Rev09](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09)**
> Windows requires RC3 Local or R3 Preview Local and Java 21 x64. Linux requires an existing working installation and graphical Java. Tested on Ubuntu 24.04 LTS. Use the matching platform ZIP and its enclosed README for installation and rollback. The older instructions below apply to earlier releases.

**Version 1.0 Beta 3 (RC3, Setup UI1) · Windows x64**  
For home flight simulation with X-Plane 12. Updated December 8, 2026.

XHSI provides separate cockpit instrument displays for X-Plane. Run the displays on the simulator PC, a second Windows computer on your home network, or both. The new host weather plugin distributes a single X-Plane radar feed to the displays.

**No coding, PowerShell commands or developer tools are needed to install or use XHSI.**

[Download the release](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta3-rc3-ui1) · [Report an XHSI problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml)

## Contents

1. [Choose your installation](#1-choose-your-installation)
2. [Before you install](#2-before-you-install)
3. [Install on the simulator PC](#3-install-on-the-simulator-pc)
4. [Install a remote workstation](#4-install-a-remote-workstation)
5. [Install a simulator host only](#5-install-a-simulator-host-only)
6. [Connect a second computer](#6-connect-a-second-computer)
7. [Use weather radar](#7-use-weather-radar)
8. [Use the instruments](#8-use-the-instruments)
9. [Navigation and terrain data](#9-navigation-and-terrain-data)
10. [Upgrade, recover or remove an installation](#10-upgrade-recover-or-remove-an-installation)
11. [Troubleshooting](#11-troubleshooting)
12. [Support and beta limitations](#12-support-and-beta-limitations)

## 1. Choose your installation

Choose the role for **each** computer, not for your entire network.

| Setup selection | Where to install | What is installed |
|---|---|---|
| **Local simulator (application + plugins)** | PC running X-Plane, with XHSI displays on that PC | Java display application, telemetry plugin, weather plugin |
| **Remote workstation (application only)** | Second PC or laptop that displays instruments | Java display application only |
| **Simulator host (plugins only)** | PC running X-Plane with displays on another PC | Telemetry plugin and weather plugin only |

- **One PC:** choose Local simulator.
- **Two PCs, displays only on the second PC:** choose Simulator host on the simulator PC and Remote workstation on the second PC.
- **Two PCs, displays on both:** choose Local simulator on the simulator PC and Remote workstation on the second PC.

```text
SIMULATOR PC                       SECOND PC (optional)
X-Plane 12                         XHSI displays
  + XHSI telemetry plugin  ----->  UDP 49020: instruments
  + XHSI weather plugin    ----->  UDP 48003: weather
  + XHSI displays (optional)
         same trusted local network
```

## 2. Before you install

### Requirements

| Requirement | Local | Remote | Host only |
|---|---|---|---|
| Windows x64 | Yes | Yes | Yes |
| Existing X-Plane 12 | Yes | No | Yes |
| Java 8 x64 (JRE) | Yes | Yes | No |
| Compatible Microsoft Visual C++ x64 runtime | Simulator PC | Not required by the Java display | Simulator PC |
| Extracted NOAA GLOBE terrain data | Required by Setup | Optional | No |
| Navigation data | Uses simulator data | Optional | No |

The simulator, Java, Microsoft runtime and navigation/terrain datasets are not bundled. The Java Development Kit (JDK) is **not** required. Java 21 is not a substitute for Java 8 in this release.

- [Java 8 x64 JRE download (Windows MSI)](https://api.adoptium.net/v3/installer/latest/8/ga/windows/x64/jre/hotspot/normal/eclipse?project=jdk). If necessary, use [the Java download page](https://adoptium.net/temurin/releases/?version=8&os=windows&arch=x64&package=jre) and choose Windows, x64, Java 8, JRE, MSI.
- [Microsoft Visual C++ x64 runtime](https://aka.ms/vc14/vc_redist.x64.exe).
- [NOAA GLOBE elevation data](https://www.ngdc.noaa.gov/mgg/topo/globe.html). See section 9 for the required files.

If the runtime installers ask for administrator permission, that is separate from XHSI Setup. XHSI Setup itself normally runs without elevation; choose folders you can write to.

### Download and extract

1. Open the project's [release page](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta3-rc3-ui1).
2. Download **XHSI-XP12-Community-v1.0-beta3-rc3-ui1-Windows-x64.zip** under Assets. Do not download GitHub's automatically generated “Source code” ZIP to install the application.
3. Use a trusted SHA-256 utility to compare the ZIP's checksum with the matching `.zip.sha256` file from the release. Always confirm the source and checksum before proceeding past any unknown-publisher warning. Setup is unsigned; do not disable antivirus or Windows security protections.
4. Right-click the ZIP in File Explorer, select **Extract All**, and choose an ordinary folder.
5. Close all XHSI display instances on the computer. If installing either host role, also close X-Plane normally.
6. Open the extracted folder and double-click **Setup.exe**. Do not run it directly from inside the ZIP.

The header should identify **Version 1.0 Beta 3 RC3 | Setup UI1**. The instrument application itself identifies as Beta 3 RC3.

## 3. Install on the simulator PC

Use this procedure when the same PC runs X-Plane and XHSI displays.

1. In Setup, select **Local simulator (application + plugins)**.
2. Under **Host weather acquisition**, choose **Keep existing / Automatic for new install** for normal use. If another weather product already requests X-Plane RADR, read section 7 before selecting Automatic.
3. **X-Plane 12 folder:** choose the folder containing `X-Plane.exe` (not its Resources or plugins subfolder).
4. **XHSI application:** choose a new application folder. Existing application folders are intentionally not overwritten. If Browse proposes an existing folder, choose a different new destination.
5. **Java 8 x64 (JRE):** accept the detected compatible runtime, or choose its `java.exe`. If none is detected, click **Download Java 8 x64 JRE (.msi)**, install the runtime, then click **Detect Again** in Setup.
6. **GLOBE terrain data:** choose the folder containing all 16 extracted files `a10g` through `p10g` (see section 9). Navigation data comes from your chosen X-Plane installation.
7. Leave **Create a desktop shortcut (optional)** unchecked unless you want one. If Setup finds different existing native plugins, review its replacement prompt; choose Yes only if you intend to replace them. Existing versions are retained for recovery.
8. Click **Install XHSI**. Wait for the **Installation successful** screen. Review the summary and click **Open installed folder** if desired, then **Finish**.
9. Start X-Plane and load an aircraft. Start XHSI by double-clicking `Launch-XHSI.cmd` in the new application folder, or use a newly created RC3 shortcut.

**Expected result:** XHSI instruments connect to the simulator. Weather appears on the navigation display when WX is selected and a weather feed and suitable precipitation are present. Allow the Automatic startup delay and rendering time.

## 4. Install a remote workstation

Use this procedure on the second PC, not the X-Plane host.

1. Connect the remote computer to the same trusted home LAN as the simulator PC.
2. Extract the release ZIP and open **Setup.exe**.
3. Select **Remote workstation (application only)**. No simulator folder or native plugins are needed.
4. Choose a new **XHSI application** folder and a compatible **Java 8 x64 (JRE)**. Use **Detect Again** after installing Java if necessary.
5. Optionally select **Navigation data** and **GLOBE terrain data**. If you skip them, navigation overlays and terrain will be limited or unavailable; telemetry and weather can still work.
6. Optionally select **Create a desktop shortcut (optional)**. Click **Install XHSI**.
7. On the **Installation successful** screen, note the listed active IPv4 addresses. Identify the one for the home network (not a VPN or virtual adapter). Click **Open installed folder** to find the launcher and **Finish** when done.
8. Follow section 6 on the simulator PC before evaluating the connection. Start the new remote `Launch-XHSI.cmd`.

**Expected result:** the remote display connects once the simulator is running and sending telemetry to the correct address. A disconnected display before the host starts is normal.

## 5. Install a simulator host only

This role is for an X-Plane PC that does not need a local XHSI application. It is also the convenient way to change host weather settings later.

1. Close X-Plane. Open **Setup.exe** from the extracted package.
2. Select **Simulator host (plugins only)**.
3. Choose the folder containing `X-Plane.exe`.
4. Select the weather acquisition mode (Automatic for ordinary use).
5. Click **Install XHSI**. If a different plugin is detected, approve the replacement only if intended. Existing files are preserved in the simulator's rollback area.
6. Confirm the **Installation successful** screen and click **Finish**.
7. Start X-Plane. Configure the remote destinations in section 6.

No Java, GLOBE or application folder is required for this role. An existing XHSI application is not changed by Host setup.

## 6. Connect a second computer

The simulator host sends telemetry and weather to enabled IPv4 destinations. XHSI does not discover remote clients automatically.

### On the second PC

1. Find your home-network IPv4 address in the Setup completion screen, or open Windows **Settings > Network & internet**, select the connected Wi-Fi or Ethernet connection, and look for its IPv4 address in the connection properties.
2. Use the address for the network shared with the simulator PC. Do not use a VPN address or the loopback address `127.0.0.1` for a different computer.
3. Launch the new RC3 application. If Windows Firewall prompts, allow access on your trusted Private network only.

### On the simulator PC

1. Start X-Plane and load an aircraft.
2. Open **Plugins > XHSI > Settings**.
3. Select an unused destination slot. Enable it and enter the remote PC's IPv4 address and **UDP port 49020**. Leave existing destinations, especially a local destination you use, unchanged.
4. Apply/save the XHSI plugin settings. Start or reconnect the remote application if needed.
5. For weather, select **Plugins > XHSI Weather > Request / Resend RADR** if using Manual mode or if destinations were changed after startup in Automatic mode. Do not do this in Disabled mode or while another product needs exclusive RADR access.
6. Select WX on the remote navigation display and allow time for data to render.

| Traffic | Destination port | Purpose |
|---|---:|---|
| Telemetry | UDP 49020 (default) | Aircraft instruments and data |
| Weather | UDP 48003 (fixed for this release) | Host radar relay to each enabled unicast destination |

The weather relay uses the XHSI plugin's enabled IPv4 unicast addresses. It does not support multicast weather forwarding. A fresh host with no saved XHSI configuration uses local loopback for weather until configured. Both RC3 display launchers receive weather passively. Use only one XHSI instance per computer for the default ports.

**Security:** keep XHSI on a trusted LAN. Do not forward these ports through your internet router or disable the firewall. The existing UDP protocol has no new authentication or encryption mechanism in this release. A guest Wi-Fi network or network isolation can prevent PC-to-PC communication.

## 7. Use weather radar

The separate `xhsi-weather` plugin on the simulator is the one component that requests RADR. All RC3 displays listen to its forwarded packets instead of competing for the simulator's feed.

| Mode | Behavior |
|---|---|
| **Keep existing / Automatic for new install** | Preserves a valid existing setting; selects Automatic for a new install. |
| **Automatic** | Makes one startup request after the flight loop and loading events stabilize (a 30-second stabilization interval). No continuous reclaim or retry. |
| **Manual** | Does not request radar at startup. You initiate it from the X-Plane menu. |
| **Disabled** | Does not request radar, even from the menu. Telemetry can still operate. |

### Start and recover weather

1. Load the aircraft and use a weather condition that has precipitation suitable for radar depiction. Start the display and select **WX** on the navigation display.
2. In Automatic mode, wait for flight loading/stabilization and rendering. Allow up to about two minutes after flight load before troubleshooting; timing varies by system and simulator conditions.
3. In Manual mode, choose **Plugins > XHSI Weather > Request / Resend RADR**. Allow additional rendering time; the project observed weather appearing in approximately 17 seconds in one retest, not a guaranteed timing.
4. To stop the relay, choose **Plugins > XHSI Weather > Stop / Cancel Weather Relay**. Cached weather may remain briefly visible. To resume in Automatic or Manual mode, select **Request / Resend RADR** once and observe the displays.
5. **Toggle UDP Logging** is available in the same menu for troubleshooting. Normal operation does not require it. Use X-Plane's `Log.txt` to inspect relay messages and counters if reporting an issue.

To change the saved mode, close X-Plane, run Setup again, choose **Simulator host (plugins only)**, select the desired explicit mode and complete installation. This avoids reinstalling the display application.

**Important:** other radar-requesting products may take the X-Plane feed. Do not use old direct-mode XHSI shortcuts with the new host relay; use the new `Launch-XHSI.cmd`. Prefer Disabled when another application must own the feed, or Manual when you want to choose when XHSI takes it. Manual requests may interrupt other products. Third-party coexistence is not guaranteed. There is no automatic repeated takeover loop.

## 8. Use the instruments

- Launch the display with `Launch-XHSI.cmd`. If you requested a new shortcut and Setup created it, it can launch the same application. Existing shortcuts are preserved, so an old shortcut may still point to an old version.
- XHSI provides separate display windows including PFD (primary flight display), ND (navigation display), EICAS/ECAM and MFD, clock, annunciators, and CDU (control display unit), as applicable to the aircraft and configuration.
- Use the application's command window menus and **Preferences ...** to select displays, configure window size/position, display style and data directories. Arrange or resize windows to suit your monitor layout; the Windows preferences include options for keeping windows on top and locking their positions. Close the application normally to retain applicable preferences.
- Select WX and appropriate range/mode for weather. For terrain, use the terrain display controls supported by the simulated aircraft and XHSI configuration. Navigation overlays depend on compatible data.
- The stock Boeing 737-800 CDU was used for the primary live acceptance. Use the CDU window to interact with supported controls. Not every aircraft or third-party FMC supports the same commands and annunciators. Do not assume that a correct display or every button behavior has been verified for your aircraft.

Start by verifying basic instruments (heading, altitude, airspeed and aircraft status) before relying on weather, terrain or CDU functionality. XHSI is an external simulation display, not an independent real-world flight instrument.

## 9. Navigation and terrain data

### Navigation data

Local Setup selects the simulator's navigation tree automatically. A remote installation can use a compatible, legally obtained X-Plane data tree, or a compatible folder containing `earth_nav.dat`, `earth_fix.dat`, `earth_awy.dat`, and `apt.dat`. Setup checks the required files when a remote navigation directory is specified. Without them, navigation overlays are limited.

Use a folder accessible to the remote PC, for example a local copy or a readable network location. Make sure the PC can still access the data when launching XHSI. Do not redistribute licensed navigation data with XHSI. For subsequent data changes, use the application's data-directory preferences and restart if required.

### GLOBE terrain elevation data

1. Download the GLOBE elevation dataset from [NOAA](https://www.ngdc.noaa.gov/mgg/topo/globe.html).
2. Extract the elevation tiles into one folder. The folder must directly contain all **16** files named `a10g`, `b10g`, ... through `p10g`. Setup validates their sizes.
3. Choose this folder in **GLOBE terrain data**. Do not select a ZIP archive or a parent folder that merely contains another nested folder with the tiles.
4. On the remote workstation you can use an accessible readable copy or mapped network drive. Verify access before launching XHSI.

GLOBE is required for a Local Setup in this release and optional for a Remote Setup. Terrain is unavailable without valid, readable data. Data is not bundled.

## 10. Upgrade, recover or remove an installation

### Upgrade from an earlier beta

1. Close XHSI and X-Plane (if updating host plugins). Retain the old installation and its settings.
2. Extract the new release to a new folder and run its Setup. Choose the same role, a **new** application folder if applicable, and your existing data locations.
3. Approve native plugin replacement only after reviewing the prompt. Same-version binaries can be retained; a different version requires consent. The new Setup does not overwrite an existing application folder.
4. After successful installation, launch the new application's `Launch-XHSI.cmd`. Do not use a prior direct-weather shortcut with the new relay. If Setup reports that an old shortcut exists, it is left unchanged; use the new folder or create a new shortcut yourself through File Explorer when ready.
5. Recheck telemetry, weather, terrain and your aircraft's supported functions. Keep previous installation files until you know the new release works for you. Application preferences are separate for the new installation; do not blindly copy an older properties file or launcher over the new one.

### If Setup fails or you need to roll back

- Use **View setup log** after an attempt. Setup protects replaced native components with transaction-specific backup records under the simulator's `XHSI-Rollback` directory. Failed deployment rollback is handled by the backend when applicable. If an error reports a rollback failure, do not keep retrying or manually mix plugin versions.
- There is no general one-click application uninstall/rollback wizard in this beta. Your previous application folder is retained. Reverting the host plugins requires compatible versions and their associated settings; use the support issue process with the setup log and backup transaction information for assistance. Do not simply run the old direct-weather launcher alongside the new relay.
- To stop using the new weather relay without removing files, use Host Setup to select Disabled. To stop an instrument client, close XHSI normally. X-Plane's Plugin Admin can be used to disable a plugin for a session if needed; confirm it is the intended plugin.

## 11. Troubleshooting

| Symptom | What to check |
|---|---|
| Setup does not detect Java | Choose Java 8 x64 JRE, install the MSI and click Detect Again. Browse to `java.exe` if necessary. Java 21 is rejected. |
| Setup reports existing application folder | Choose a new application folder. The previous one is preserved. |
| Replacement confirmation appears | Setup detected a different native plugin. Read the listed components and simulator path; approve only if intended. |
| Plugin missing from X-Plane menu | Check the selected X-Plane folder, close/reopen X-Plane, verify the compatible VC++ x64 runtime and inspect `Log.txt` for plugin load errors. |
| Instruments not connected | Load an aircraft; confirm the correct role, enabled destination IPv4 and matching UDP 49020. Check trusted private-network firewall settings and close duplicate instances. |
| Instruments work but no weather | Select WX, verify precipitation, mode and the host weather plugin. Wait through startup. In Manual mode request RADR; in Disabled mode absence is expected. Check for another RADR requester. |
| Weather disappeared after another app launched | Another requester may own the feed. Stop the competing request or choose the appropriate host mode; use Request / Resend RADR only when you intend XHSI to acquire it. |
| Remote weather unavailable but local works | Confirm the remote destination is enabled in XHSI settings, use IPv4 unicast, verify UDP 48003 access, then resend RADR in Automatic/Manual after destination changes. |
| Terrain blank | Confirm all 16 valid GLOBE files, readable path, and appropriate display settings. If a network drive is used, reconnect it. |
| Map overlays missing | Configure compatible navigation data. Remote Setup allows omitting it. |
| Old version launches | Use `Launch-XHSI.cmd` from the new application folder, not an old shortcut. |
| Setup error | Read the error, click View setup log, and keep the log and backup records before retrying. Do not disable security software. |

### Helpful diagnostic files

- Setup: click **View setup log**. Logs are stored under `%LOCALAPPDATA%\XHSI\SetupLogs`.
- X-Plane: `Log.txt` in the simulator installation folder. Search for `XHSI-weather:` or plugin loading errors. The weather menu includes optional UDP logging.
- XHSI: describe the version shown by the application, aircraft, settings, and the symptom. Share only relevant log excerpts; redact private paths, names, IP addresses and unrelated details before posting publicly.

## 12. Support and beta limitations

[Report an XHSI problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with the release version, X-Plane version, Windows version, aircraft, installation role, weather mode if applicable, expected result, actual result, steps to reproduce, and relevant redacted log excerpts. Do not include passwords, tokens, private network details or commercial data.

Beta 3 RC3 UI1 passed 10 isolated installer scenarios; the three installation roles and three weather modes were validated across the configured Windows test systems. Remote-only and simultaneous local/remote weather, manual recovery and normal plugin unload passed. The corrected graphical installer was accepted in an isolated test on the desktop display. Earlier manual acquisition and log-check attempts failed before successful retesting; the initial cause was not established. Completely fresh simulator/Java environments, every DPI/resolution and third-party coexistence have not been exhaustively validated. Earlier tests reported intermittent telemetry interruptions and native shutdown warnings. Radar depiction is approximate; some third-party CDU behavior and copilot EXEC activation remain unverified, and general stock FMC MSG annunciation remains unsupported.

This is free and open-source community software, independently maintained by Boricua66 from XHSI revision 457. See the included `LICENSE`/GPL text, `NOTICES.md` and component license files. Original [XHSI project](https://sourceforge.net/projects/xhsi/) contributor attribution is preserved. No endorsement by Laminar Research or aircraft manufacturers is implied.

**For flight simulation only. Not for real-world navigation.**
