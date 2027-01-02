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
(Get-FileHash -Algorithm SHA256 '.\XHSI-XP12-Community-Windows-x64-Full-Installer-R4.zip').Hash
~~~

For the upgrade use this instead.

~~~powershell
(Get-FileHash -Algorithm SHA256 '.\XHSI-XP12-Community-Windows-x64-Unified-Upgrade-R4.zip').Hash
~~~

Compare the entire hash to the first value in the matching checksum file. Letter case does not matter. If it differs, stop. Close X-Plane and XHSI. Right-click the ZIP, choose **Extract All** and open the extracted folder.

## 3A. New installation

**Windows Setup is unsigned.** If SmartScreen says the app is unrecognized, check that you downloaded the ZIP from our official GitHub release and that its SHA-256 checksum matches. If both checks pass and you trust the source, you can choose **More info → Run anyway** if Windows offers it. If you’re unsure, cancel.

If the checksum differs or antivirus identifies a specific threat, stop. Please report the ZIP filename and exact alert through GitHub or the forum. If your organization blocks installation, contact your IT administrator.

1. Open **Setup.exe** only after verifying the ZIP.
2. Select the existing X-Plane 12 folder containing `Resources`. Choose a new, unused XHSI folder. Setup installs XHSI and its plugins. It does not install X-Plane.
3. Confirm Java 21 x64. If you just installed Java, click **Detect Again**. Leave GLOBE blank unless you have the complete extracted terrain tiles. Without those tiles, terrain display is unavailable. [Add terrain later](#add-globe-terrain-after-installation).
4. Review the weather and shortcut choices. Click **Install XHSI**, wait for **Installation successful**, then **Finish**. Skip to step 4.

## 3B. Upgrade

Keep the extracted upgrade folder and the separate backup folder. You need both for rollback. Close other Java applications first. To locate Java 21 in a default Temurin installation, run this in PowerShell.

~~~powershell
(Get-ChildItem 'C:\Program Files\Eclipse Adoptium\*21*\bin\java.exe').FullName
~~~

If there’s no result, locate the installed Java 21 x64 folder and use its `bin\java.exe`, or install Java from the link above.

Use a fresh Windows PowerShell window and close it afterward. Open the extracted README at **Upgrade**. Run its PowerShell instructions from the extracted folder. Replace the sample paths with your X-Plane folder, the existing XHSI folder containing `Launch-XHSI.cmd`, and your Java 21 `java.exe`. Use `Upgrade-Beta4.ps1` with the Install action. Keep the rollback folder it reports. The upgrade preserves preferences and the existing weather plugin.

## 4. Start and check

Load an aircraft in X-Plane. Start XHSI with the shortcut or `Launch-XHSI.cmd`.

In **XHSI → Preferences → System**, find **Menu settings control the displays for ...**. Check this setting after an upgrade, too.

- The stock 737-800 captain’s range and flight mode features require **Pilot (standard X-Plane settings)**.
- Choose **Instructor (independent settings)** if you want to control the XHSI map range independently of the cockpit.

If you change the setting, click **OK** and restart XHSI.

Check that the displayed heading selection follows the cockpit. The title may still show Beta 3 RC3. Check the README hashes or, after an upgrade, `Beta4-Installed.txt`.

## If something goes wrong

Close both applications. For a full installation, use `Remove-XHSI.cmd` in the XHSI folder, or the extracted download if setup was interrupted. For an upgrade, use **Rollback** in the upgrade README from the extracted upgrade folder with the saved backup path shown in `Beta4-Installed.txt`. After an interruption, follow `HOW-TO-ROLLBACK.txt` in the backup. Rollback discards subsequent settings changes. Never interchange those procedures.

## Add GLOBE terrain after installation

You can add terrain without reinstalling XHSI. Use the PC that runs XHSI.

1. Download all 16 tiles from [NOAA GLOBE](https://www.ngdc.noaa.gov/mgg/topo/globeget.html) and extract them into one permanent folder, for example `C:\XHSI-Data\GLOBE`. Open that folder and check that you see files named `a10g` through `p10g` directly inside it. If you still see compressed files or separate tile folders, finish extracting the files first.
2. In the XHSI control window, open **XHSI → Preferences ... → System**. The folder setting is on **System**, even though there is also an **EGPWS** tab.
3. Click **Browse** beside **EGPWS database directory**, select the folder containing the 16 files and click **OK** in Preferences.
4. Restart XHSI and reopen **System** to confirm the folder was saved. To show terrain on the navigation display, select **ND → Symbols → TERRAIN**.

If terrain is missing, check the saved folder and filenames first. If you move the tiles later, repeat steps 2–4.

## Optional recording and playback

From the installed XHSI folder with XHSI closed, choose one command. Use a new filename to avoid overwriting a recording. Close the instrument window to finish recording. Avoid File → Quit. Replay loops until closed. Only replay trusted files. Windows replay startup remains unverified.

~~~powershell
& (Get-Content .\java-path.txt -TotalCount 1) -jar .\XHSI-XP12-Community.jar --record flight.rec
& (Get-Content .\java-path.txt -TotalCount 1) -jar .\XHSI-XP12-Community.jar --replay flight.rec
~~~

[Report a problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with the ZIP filename, OS, X-Plane version, aircraft and what you saw. Remove personal details from logs and screenshots. Reporting on GitHub requires an account. Prefer the [forum thread](https://forums.x-plane.org/forums/topic/355072-xhsi-xp12-community-edition-beta-4-windows-x64-r4-and-linux-x64-rev09-full-installers-and-upgrades/)? Reply there with the same details.

[Beta 4 limits](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09) · [Previous releases](https://github.com/Boricua66/XHSI-XP12/releases)
