# XHSI XP12 Community Edition — Beta 4

Display X-Plane 12 flight instruments, navigation maps and weather radar in separate windows.

## Which download do I need?

**Already running Windows R4 or Linux Rev09? You’re up to date.** The full installers give new users the same Beta 4 application in one installation. No earlier XHSI download is needed.

- **Windows x64 R4** requires X-Plane 12 and XHSI on the same PC and 64-bit Java 21. Upgrade only from an unmodified Beta 3 RC3 Local or Beta 4 R3 Preview Local installation.
- **Linux x64 Rev09** supports one computer or a separate display computer. Use desktop Java on the display machine. Tested on Ubuntu 24.04 LTS. The upgrade requires a working XHSI installation.

If your existing installation doesn’t qualify, keep it in place and [ask for help](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml). Don’t use the full installer to overwrite it.

**[Open Beta 4 downloads on GitHub](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09)** and expand **Assets**. Choose the ZIP in your row. Download its matching `.zip.sha256` too. The two automatic source archives aren’t installers.

| Platform | First time installing XHSI | Already have a supported installation |
|---|---|---|
| Windows x64 | [Windows R4 full installer ZIP](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Full-Installer-R4.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Full-Installer-R4.zip.sha256) | [Windows R4 upgrade ZIP](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Unified-Upgrade-R4.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Unified-Upgrade-R4.zip.sha256) |
| Linux x64 | [Linux Rev09 full installer ZIP](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Full-Installer-Rev09.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Full-Installer-Rev09.zip.sha256) | [Linux Rev09 upgrade ZIP](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Unified-Upgrade-Rev09.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Unified-Upgrade-Rev09.zip.sha256) |

[Windows instructions](USER-GUIDE.md) · [Linux instructions](Linux/README.md)

![Weather radar on the XHSI navigation display and the X-Plane cockpit display](XHSI-instruments.png)

Close X-Plane and XHSI, verify the ZIP and extract it outside your installation. Follow the included README and keep the application and plugin together. The platform ZIPs include source, build instructions and licenses.

## What to expect in Beta 4

The captain’s primary flight display and navigation display changes focus on the stock Laminar 737-800 in Pilot mode. They include flight mode labels, glideslope guidance when only the vertical signal is available, and range selection from the XHSI menu. Windows gains stippled radar returns and raw-packet replay. Linux retains the Rev08 weather display. Other aircraft can behave differently.

- The window title can still say **Beta 3 RC3**. Keep your ZIP name and check the file hashes in its README to identify the build.
- After a loss of data, mode labels sometimes stayed visible for about two seconds in Ubuntu testing, missing our one-second target. This is not a guaranteed maximum. White ALT HOLD can obscure an armed G/S or V/S label. An extra glideslope diamond may appear on the ground.
- A separate display computer cannot verify a remote plugin. Check it on the simulator computer. Windows replay startup and radar start/stop haven’t been verified end to end. Use trusted recordings, give each a unique name and close the XHSI window to finish recording. Avoid File > Quit.
- These packages have not been checked live in X-Plane or across two physical computers. A glideslope diamond at the limit of the scale can appear hollow instead of filled. Let only one program request X-Plane weather radar. Read the included limitations before use.

For flight simulation only.

[Report a problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with the ZIP filename, OS, X-Plane version, aircraft and what you saw. For two computers, include which one runs each part. Remove personal details from logs and screenshots.

## Project and credits

Boricua66 independently maintains this free, open-source community edition based on revision 457 of the [original XHSI project](https://sourceforge.net/projects/xhsi/). Each platform ZIP includes source, build instructions, licenses and contributor notices. [Previous releases](https://github.com/Boricua66/XHSI-XP12/releases)
