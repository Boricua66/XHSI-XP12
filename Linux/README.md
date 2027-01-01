# Linux x64 Rev09 | XHSI for X-Plane 12

Tested on Ubuntu 24.04 LTS with Java 21. Use desktop Java 21. Java 8 compatibility mentioned in the upgrade README is unverified. Other x86-64 distributions may work. Install X-Plane 12 on the simulator computer and a graphical Java runtime on the display computer. On Ubuntu, use `openjdk-21-jre`. The headless package alone cannot display instruments.

## 1. Choose one download

Already on Rev09? No installation needed. Otherwise open [Beta 4 → Assets](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09).

- **New installation** — [XHSI-XP12-Community-Linux-x64-Full-Installer-Rev09.zip](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Full-Installer-Rev09.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Full-Installer-Rev09.zip.sha256)
- **Working XHSI installation** — [XHSI-XP12-Community-Linux-x64-Unified-Upgrade-Rev09.zip](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Unified-Upgrade-Rev09.zip) · [SHA-256](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-beta4-windows-r4-linux-rev09/XHSI-XP12-Community-Linux-x64-Unified-Upgrade-Rev09.zip.sha256)

Keep an existing installation intact. If it’s broken or you’re unsure which version you have, [ask for help](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) first.

## 2. Verify and extract

Save the ZIP and matching `.zip.sha256` together. In that folder run the matching command. For a new installation use

~~~bash
sha256sum -c XHSI-XP12-Community-Linux-x64-Full-Installer-Rev09.zip.sha256
~~~

For an upgrade use

~~~bash
sha256sum -c XHSI-XP12-Community-Linux-x64-Unified-Upgrade-Rev09.zip.sha256
~~~

Continue only if the result says **OK**. Close X-Plane and XHSI, extract the ZIP and open a terminal in the extracted folder. Run as your normal user.

~~~bash
bash install.sh
~~~

## 3A. New installation

- **One computer** — choose **1**. Select the existing X-Plane root and a new XHSI folder.
- **Two computers** — choose **2** on the simulator machine first. Wait for **PASS**. Compare both plugin hashes there with the README. Then run the same full installer on the display machine, choose **3** and type `REMOTE` when prompted. For navigation data, select the local X-Plane folder or a local copy of its data on the display computer. Pressing Enter to skip leaves maps without navigation data. Two physical computers have not been tested together.

Enter paths without quotes. GLOBE is optional. Without its terrain tiles the terrain display is unavailable. [Add terrain later](#add-globe-terrain-after-installation). Check the proposed changes, type `y` and wait for **PASS**. Continue to [step 4](#4-start-and-check) to choose the display mode.

## 3B. Upgrade

The upgrade backs up the existing weather plugin, if present, and writes the Rev08 weather plugin again. Its display behavior is unchanged. Keep the extracted folder for recovery.

On one computer choose both existing folders. On two computers upgrade the simulator first, skipping the display folder. After **PASS**, verify the plugins there. On the display computer skip the X-Plane folder and confirm `REMOTE` if prompted. Finish both sides before starting either application. Keep the backups. Check the saved display mode in [step 4](#4-start-and-check).

## 4. Start and check

**A second computer does not require Instructor mode.** `REMOTE` tells the installer that X-Plane runs on another computer. It does not select the display mode.

When you open XHSI on the display computer, go to **XHSI → Preferences → System → Menu settings control the displays for ...**

- Choose **Pilot (standard X-Plane settings)** to follow the captain’s controls and use the stock 737-800 captain’s range and flight mode features.
- Choose **Instructor (independent settings)** if you want to change the XHSI map range independently of the cockpit.

If you change the setting, click **OK** and restart XHSI.

Load an aircraft in X-Plane. On a trusted home network with two computers, open **Plugins → XHSI → Settings** and add the display computer’s IPv4 address as a destination on UDP 49020. Save. Weather uses UDP 48003. Choose **Plugins → XHSI Weather → Request / Resend RADR**. If the display computer has an active firewall, allow those two UDP ports only from the simulator’s local IPv4 address. See the full installer README under Two computers. Keep these ports private. With X-Plane closed, you can set `Resources/plugins/xhsi-weather/mode.txt` on the simulator to `Automatic`, `Manual` or `Disabled`.

Use **XHSI XP12 Community** in the applications menu if installed, or the launcher identified in the README. Check that the heading selection follows the cockpit. The title may still show Beta 3 RC3. Use the file hashes in the README to identify your build.

## Removal and recovery

Close both programs. From the matching extracted folder use `bash install.sh --remove` for a full installation or `bash install.sh --restore` for the last scripted upgrade. Restore only returns to the most recent backup. On two computers follow the matching README on each machine. Undo any destination and firewall rules you added for XHSI when removing it.

## Add GLOBE terrain after installation

You can add terrain without reinstalling XHSI. On a two-computer setup, do this on the display computer.

1. Download all 16 tiles from [NOAA GLOBE](https://www.ngdc.noaa.gov/mgg/topo/globeget.html) and extract them into one permanent folder, for example `~/XHSI-Data/GLOBE`. Open that folder and check that you see files named `a10g` through `p10g` directly inside it. Keep the filenames lowercase. If you still see compressed files or separate tile folders, finish extracting the files first.
2. In the XHSI control window, open **XHSI → Preferences ... → System**. The folder setting is on **System**, even though there is also an **EGPWS** tab.
3. Click **Browse** beside **EGPWS database directory**, select the folder containing the 16 files and click **OK** in Preferences.
4. Restart XHSI and reopen **System** to confirm the folder was saved. To show terrain on the navigation display, select **ND → Symbols → TERRAIN**.

If terrain is missing, check the saved folder and filenames first. If you move the tiles later, repeat steps 2–4.

## Optional recording and playback

From the installed XHSI folder with XHSI closed, choose one command. Use a new filename to avoid overwriting a recording. Close the instrument window to finish recording. Avoid File → Quit. Replay loops until closed. Only replay trusted files. 

~~~bash
java -jar XHSI-XP12-Community.jar --record flight.rec
java -jar XHSI-XP12-Community.jar --replay flight.rec
~~~

[Report a problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with the ZIP filename, OS, X-Plane version, aircraft and what you saw. For two computers, include which one runs each part. Remove personal details from logs and screenshots. Reporting on GitHub requires an account. Prefer the [forum thread](https://forums.x-plane.org/forums/topic/355072-xhsi-xp12-community-edition-beta-4-windows-x64-r4-and-linux-x64-rev09-full-installers-and-upgrades/)? Reply there with the same details.

[Beta 4 limits](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09) · [Previous releases](https://github.com/Boricua66/XHSI-XP12/releases)
