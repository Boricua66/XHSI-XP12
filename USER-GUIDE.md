# Windows x64 R4 | XHSI for X-Plane 12

Use this guide when XHSI and X-Plane run on **the same Windows PC**. Install X-Plane 12 first. You also need [Java 21 x64](https://api.adoptium.net/v3/installer/latest/21/ga/windows/x64/jre/hotspot/normal/eclipse?project=jdk). Java 8 instructions from earlier versions do not apply.

## 1. Choose one download

Already on R4? No installation needed. Otherwise open [Beta 4 → Assets](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09).

- **New installation** — [XHSI-XP12-Community-Windows-x64-Full-Installer-R4.zip](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Full-Installer-R4.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Full-Installer-R4.zip.sha256)
- **Original Beta 3 RC3 Local or Beta 4 R3 Preview Local** — [XHSI-XP12-Community-Windows-x64-Unified-Upgrade-R4.zip](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Unified-Upgrade-R4.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Windows-x64-Unified-Upgrade-R4.zip.sha256)

For another version, modified files or separate PCs, stop and [ask for help](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml). Do not delete a working setup.

## 2. Verify and extract

Save the ZIP and its matching `.zip.sha256` in the same folder. Open PowerShell there and run the line for your ZIP.

~~~powershell
Get-FileHash -Algorithm SHA256 '.\XHSI-XP12-Community-Windows-x64-Full-Installer-R4.zip'
~~~

For the upgrade use this instead.

~~~powershell
Get-FileHash -Algorithm SHA256 '.\XHSI-XP12-Community-Windows-x64-Unified-Upgrade-R4.zip'
~~~

Compare the entire hash to the first value in the matching checksum file. If it differs, stop. Close X-Plane and XHSI. Right-click the ZIP, choose **Extract All** and open the extracted folder.

## 3A. New installation

1. Open **Setup.exe**. The installer is unsigned. If you cannot verify the download or your computer blocks it, stop and ask for help.
2. Select the existing X-Plane 12 folder containing `Resources`. Choose a new, unused XHSI folder. Setup installs XHSI and its plugins. It does not install X-Plane.
3. Confirm Java 21 x64. If you just installed Java, click **Detect Again**. Leave GLOBE blank unless you have the complete extracted terrain tiles. Without those tiles, terrain display is unavailable.
4. Review the weather and shortcut choices. Click **Install XHSI**, wait for **Installation successful**, then **Finish**. Skip to step 4.

## 3B. Upgrade

Use a fresh Windows PowerShell window and close it afterward. Open the extracted README at **Upgrade**. Run its PowerShell instructions from the extracted folder. Replace the sample paths with your X-Plane folder, the existing XHSI folder containing `Launch-XHSI.cmd`, and your Java 21 `java.exe`. Use `Upgrade-Beta4.ps1` with the Install action. Keep the rollback folder it reports. The upgrade preserves preferences and the existing weather plugin.

## 4. Start and check

Load an aircraft in X-Plane. Start XHSI with the shortcut or `Launch-XHSI.cmd`. Check that the displayed heading selection follows the cockpit. The title may still show Beta 3 RC3. Check the README hashes or, after an upgrade, `Beta4-Installed.txt`.

## If something goes wrong

Close both applications. For a full installation, use `Remove-XHSI.cmd` in the XHSI folder, or the extracted download if setup was interrupted. For an upgrade, use **Rollback** in the upgrade README with the saved backup folder. Never interchange those procedures.

[Report a problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with the ZIP filename, OS, X-Plane version, aircraft and what you saw. For two computers, include which one runs each part. Remove personal details from logs and screenshots.

[Beta 4 limits](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09) · [Previous releases](https://github.com/Boricua66/XHSI-XP12/releases)
