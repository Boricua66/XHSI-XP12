# XHSI XP12 Community Edition — Beta 3 (RC3 / Setup UI1)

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
