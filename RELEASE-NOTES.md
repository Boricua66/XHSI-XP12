# Beta 4 public beta — Windows x64 R4 and Linux x64 Rev09

[Downloads and checksums](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09) · [Windows guide](USER-GUIDE.md) · [Linux guide](Linux/README.md)

**Already running Windows R4 or Linux Rev09? You’re up to date.** The full installers give new users the same Beta 4 application in one installation. No earlier XHSI download is needed.

- **Windows x64 R4** requires X-Plane 12 and XHSI on the same PC and 64-bit Java 21. Upgrade only from an unmodified Beta 3 RC3 Local or Beta 4 R3 Preview Local installation.
- **Linux x64 Rev09** supports one computer or a separate display computer. Use desktop Java 21 on the display machine. Tested on Ubuntu 24.04 LTS. The upgrade requires a working XHSI installation.

If your existing installation doesn’t qualify, keep it in place and [ask for help](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml). Don’t use the full installer to overwrite it.

**Windows Setup is unsigned.** If SmartScreen says the app is unrecognized, check that you downloaded the ZIP from our official GitHub release and that its SHA-256 checksum matches. If both checks pass and you trust the source, you can choose **More info → Run anyway** if Windows offers it. If you’re unsure, cancel.

If the checksum differs or antivirus identifies a specific threat, stop. Please report the ZIP filename and exact alert through GitHub or the forum. If your organization blocks installation, contact your IT administrator.

For the matching source, use the `Source` folder in your platform ZIP. GitHub’s automatic source archives contain older code.

## Beta 4 changes and limitations

The captain’s primary flight display and navigation display changes focus on the stock Laminar 737-800 in Pilot mode. They include flight mode labels, glideslope guidance when only the vertical signal is available, and range selection from the XHSI menu. Windows gains stippled radar returns and raw-packet replay. Linux retains the Rev08 weather display. Other aircraft can behave differently.

Range selection passed offline and at 40 and 80 NM in a parked Ubuntu check. The Windows parked check used an earlier build. The glideslope-only correction was verified by replay. The final packages have no live flight verification.

- The window title can still say **Beta 3 RC3**. Keep your ZIP name and check the file hashes in its README to identify the build.
- After a loss of data, mode labels sometimes stayed visible for about two seconds in Ubuntu testing, missing our one-second target. This is not a guaranteed maximum. White ALT HOLD can obscure an armed G/S or V/S label. An extra glideslope diamond may appear on the ground.
- A separate display computer cannot verify a remote plugin. Check it on the simulator computer. Windows replay startup and radar start/stop haven’t been verified end to end. Use trusted recordings, give each a unique name and close the XHSI window to finish recording. Avoid File > Quit.
- These packages have not been checked live in X-Plane or across two physical computers. A glideslope diamond at the limit of the scale can appear hollow instead of filled. Let only one program request X-Plane weather radar. Read the included limitations before use.

For flight simulation only.

[Report a problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with the ZIP filename, OS, X-Plane version, aircraft and what you saw. For two computers, include which one runs each part. Remove personal details from logs and screenshots. Reporting on GitHub requires an account. Prefer the [forum thread](https://forums.x-plane.org/forums/topic/355072-xhsi-xp12-community-edition-beta-4-windows-x64-r4-and-linux-x64-rev09-full-installers-and-upgrades/)? Reply there with the same details.

---

## Historical notes only — use Beta 4 above for installation

### XHSI XP12 Community Edition — Beta 3 (RC3 / Setup UI1)

**Public Windows x64 beta prerelease** · December 8, 2026

Beta 3 expands XHSI from a single-computer installation to a flexible simulator-host and remote-display arrangement. The host acquires a single radar feed and distributes it to local and remote displays. Setup has also been redesigned to make installation easier and clearer.

## Download and install

- Download `XHSI-XP12-Community-v1.0-beta3-rc3-ui1-Windows-x64.zip` under **Assets** and its matching `.zip.sha256` checksum. The ZIP includes the accepted executable payloads, corresponding source archive, licenses, and new public documentation.
- Read the [User Guide](https://github.com/Boricua66/XHSI-XP12/blob/v1.0-beta3-rc3-ui1/USER-GUIDE.md) or open `USER-GUIDE.html` in the ZIP. A separate HTML guide is also available under Assets for offline reading and printing.
- Extract the entire ZIP, close XHSI and (for host installations) X-Plane, then double-click **Setup.exe**. No PowerShell commands are required for ordinary users. Java 8 x64 is required for the two display roles. Install to a new application folder; the old one is retained.

## Highlights

- Local simulator, remote workstation, and host-only graphical installation.
- Native P04 weather relay with persistent Automatic, Manual, or Disabled acquisition.
- Standard local/remote launchers receive the radar feed passively; remote weather uses the enabled host destinations on UDP 48003.
- Clear plugin replacement prompt, visible authorization controls, optional desktop shortcut, role-specific fields, actionable error messages and a dedicated completion screen.
- Existing host plugin backups and rollback transactions, with package integrity checks.
- Updated public README, installation instructions, troubleshooting guide and offline manual.

## Validation

10 isolated installation scenarios passed, including consent refusal and rollback. All three roles and all three weather modes were validated on configured systems. Live validation demonstrated remote-only weather, simultaneous local and remote weather, recovery after interruption, regression checks for CDU/terrain/telemetry/configured navigation, and normal weather-plugin unload. The final UI-only correction passed an isolated graphical acceptance test. The distributed Java JAR, both native plugins, launchers and backend installers are the unchanged accepted RC3 payloads; Setup.exe is the accepted UI1 build. The public package refresh changes documentation and the source/archive checksum, not executable payloads.

## Known limitations

- Third-party weather coexistence, completely fresh dependency/simulator installations, and every screen resolution/DPI setting are not exhaustively tested. XHSI does not continuously reclaim RADR from other products. Do not use old direct-weather launchers with the host relay.
- Earlier Manual acquisition/log-check attempts failed, then passed retests; the initial causes were not established.
- Radar depiction is approximate. Stock B738 was the primary live test aircraft; third-party CDU compatibility and copilot EXEC are not fully validated. General stock FMC MSG remains unsupported. Earlier engineering tests observed intermittent telemetry interruptions and native shutdown warnings.
- Setup is unsigned. Verify the release checksum before running it. No in-place application upgrade or general one-click uninstall is provided.

This is a community beta, not a claim of defect-free production quality. Retain your previous installation until you have verified this version on your own setup. Report issues with redacted logs through [GitHub Issues](https://github.com/Boricua66/XHSI-XP12/issues).

Original XHSI licenses and contributor attribution are preserved. For flight simulation only; not for real-world navigation.
