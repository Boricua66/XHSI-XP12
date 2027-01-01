# XHSI XP12 Community Edition. Linux x64

> **[Beta 4 public beta upgrades • Windows x64 R4 and Linux x64 Rev09](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09)**
> Windows requires RC3 Local or R3 Preview Local and Java 21 x64. Linux requires an existing working installation and graphical Java. Tested on Ubuntu 24.04 LTS. Use the matching platform ZIP and its enclosed README for installation and rollback. The older instructions below apply to earlier releases.
**[Download the Linux x64 installer ZIP (Rev08)](https://github.com/Boricua66/XHSI-XP12/releases/download/v1.0-r2-wx012a-linux-installer/XHSI-XP12-Community-R2-WX012A-Linux-x64-Upgrade-Rev08.zip)**

## Linux upgrade

This package is intended exclusively for existing XHSI installations. Fresh installations are outside its scope.

**If you are already running the Linux R2 + WX-012A pre-release and everything is working correctly, you do not need to install this package.** The application and plugin binaries are unchanged.

This distribution simplifies installation and weather configuration.

This package assumes you already have a working XHSI installation and a graphical Java runtime.

Your existing navigation resources, terrain data and personal preferences should remain in place.

**Do not translate** file names, folder names, configuration values, menu commands or terminal commands shown in code blocks.

## Run the installer

Close X-Plane and XHSI. Extract the ZIP outside both installations. Open a terminal in the extracted folder and run this command as your usual desktop user.

~~~bash
bash install.sh
~~~

**One computer.** Choose both folders. **Two computers.** Run the script on each computer. On the simulator, skip the XHSI folder. On the display computer, skip the X-Plane folder. Finish both installations before starting either application.

The script checks all three package binaries and the supplied weather file first. The examples below use sample paths. Your folders, numbers, dates and weather value will vary. Press Enter after typing a reply. **Enter alone** takes the default for that question.

### 1. Choose the X-Plane folder

Choose the main X-Plane folder containing `Resources/plugins`. On a display-only computer, skip this step with `S`.

~~~text
Looking for X-Plane folders...
  1) /home/pilot/X-Plane 12
Enter selects 1. Check the path before accepting.
X-Plane - number, folder path without quotes, or S to skip:
~~~

| Your reply | What happens |
|---|---|
| **Enter** | Selects folder 1. If there are no matches, the question repeats. |
| A displayed number, e.g. `1` | Selects that folder. Use the number exactly as shown. |
| An existing path | Type it without quotes. Keep spaces. Full paths, paths starting with `~/` and relative paths work. |
| `S`, `s`, `skip`, `Skip`, `SKIP` | Skips the simulator on this computer. |

**At either folder question**, press Enter for the default, choose a listed number, type an existing folder path, or use `S` to skip. At the XHSI question, `M` shows the rest while folders are hidden. The tables list the accepted spellings.

If no folders match, the first message below appears. An unlisted number gives the second message and the installer asks again. The installer treats any other unrecognized reply as a path. If that folder does not exist, it stops with the third message. **Nothing has changed on your computer.**

~~~text
No match. Type an existing folder or S to skip.
Choose a listed number.
FAIL - Folder not found: <folder>
~~~

### 2. Choose the XHSI application folder

The initial list shows **at most five folders**. The installer prioritizes folders containing both `XHSI.properties` and an XHSI JAR. It lists these folders most recently used first, using the modification time of `XHSI.properties` to estimate recent use. Folders with only the preferences follow, then those with only a JAR. Check that the path belongs to your active installation. A backup can contain the same files.

~~~text
Looking for XHSI folders...
  1) /home/pilot/XHSI Application
  2) /home/pilot/XHSI 2
  3) /home/pilot/Displays/XHSI
  4) /home/pilot/XHSI Test
  5) /home/pilot/Old XHSI
M to show the remaining 2 folders, or type a folder path.
Enter selects 1. Check the path before accepting.
XHSI - number, folder path without quotes, or S to skip:
~~~

| Your reply | What happens |
|---|---|
| **Enter** | Selects folder 1, even after expanding the list. With no matches, the question repeats. |
| A displayed number, e.g. `3` | Selects that folder. To choose a hidden number, first show the rest. |
| `M` or `m` | Shows all remaining folders when more are available. The question repeats. |
| An existing path | Type it without quotes, including any spaces. Full paths, `~/` and relative paths work without expanding the list. |
| `S`, `s`, `skip`, `Skip`, `SKIP` | Skips the display application on this computer. Skipping both roles stops the installer. |

After `M`, numbering continues. The option is available only while folders are hidden.

~~~text
  6) /home/pilot/Second display
  7) /home/pilot/XHSI Archive
XHSI - number, folder path without quotes, or S to skip:
~~~

If the display computer lacks Java, the installer warns you here. Installation can continue. Install a graphical Java runtime and make sure the `java` command is available before launching XHSI.

~~~text
WARNING - Java was not found. XHSI cannot start until a desktop Java runtime is installed and java is on PATH.
~~~

### 3. Check the weather mode on the simulator

This step appears only if you selected X-Plane. The file is `Resources/plugins/xhsi-weather/mode.txt`. If another application needs exclusive radar access, cancel at the plan before enabling automatic acquisition and use the manual instructions below.

**Missing file.** The script will add the supplied file if you approve the plan. No separate question appears.

~~~text
Missing mode.txt. Automatic will be installed if you confirm.
~~~

**Recognized first line.** The script preserves the file and shows one of these messages.

~~~text
Keeping mode.txt: Automatic
Keeping mode.txt: Manual
Keeping mode.txt: Disabled
~~~

**Unrecognized first line.** The script shows the value it read, then asks whether to use the supplied file. Here is an example.

~~~text
Unrecognized first line of mode.txt: Automatique
Use Automatic instead? [y/N]
~~~

| Your reply | What happens |
|---|---|
| `y`, `Y`, `yes`, `Yes`, `YES` | Replaces the file with the supplied `Automatic` file if you also approve the plan. |
| **Enter**, `n` or any other reply | Keeps the current file. The following message appears. |

~~~text
Keeping the unrecognized value. Weather acquisition will remain disabled.
~~~

### 4. Review the plan and confirm

Check both paths and the proposed backup location. Each existing item to be backed up has its own line. The example shows one computer with an existing weather file. The script lists only the items that apply to your selection.

~~~text
XHSI R2 + WX-012A | install
Simulator: /home/pilot/X-Plane 12
Display:   /home/pilot/XHSI Application
Backup folder: /home/pilot/XHSI-Backups/20261218T210000.123456789Z
  Back up: /home/pilot/X-Plane 12/Resources/plugins/XHSI2_plugin
  Back up: /home/pilot/X-Plane 12/Resources/plugins/xhsi-weather
  Back up: /home/pilot/X-Plane 12/Resources/plugins/XHSI_plugin.cfg
  Back up: /home/pilot/XHSI Application/XHSI-XP12-Community.jar
  Back up: /home/pilot/XHSI Application/XHSI.properties
  Back up: /home/pilot/.local/share/applications/xhsi-xp12-community.desktop
  Install: /home/pilot/X-Plane 12/Resources/plugins/XHSI2_plugin/64/lin.xpl
  Install: /home/pilot/X-Plane 12/Resources/plugins/xhsi-weather/64/lin.xpl
  Keep: /home/pilot/X-Plane 12/Resources/plugins/xhsi-weather/mode.txt
  Install: /home/pilot/XHSI Application/XHSI-XP12-Community.jar
  Optional menu shortcut after PASS: /home/pilot/.local/share/applications/xhsi-xp12-community.desktop
Existing preferences and plugin settings stay in place. Installed files will be verified.
Proceed with install? [y/N]
~~~

| Your reply | What happens |
|---|---|
| `y`, `Y`, `yes`, `Yes`, `YES` | Confirms the backup and installation. Save the backup location. |
| **Enter**, `n` or any other reply | Cancels before making changes. |

If you agreed to correct an unrecognized mode or the file was missing, the weather line changes to the following.

~~~text
  Set Automatic: /home/pilot/X-Plane 12/Resources/plugins/xhsi-weather/mode.txt
~~~

On separate computers, one of the two paths reads `skipped`. Only the selected role is installed locally.

~~~text
Simulator: /home/pilot/X-Plane 12
Display:   skipped
~~~

~~~text
Simulator: skipped
Display:   /home/pilot/XHSI Application
~~~

If you cancel, you see this message.

~~~text
Cancelled. No files changed.
~~~

### 5. Check the result

After confirmation, the script prints the actual backup location. Wait for the verification result. PASS confirms all three package binaries and the installed binaries for the selected roles. The menu shortcut comes next on the display computer.

~~~text
Backup location: /home/pilot/XHSI-Backups/20261218T210000.123456789Z
PASS - Three package binaries and all selected installed binaries verified.
~~~

**Simulator only.** Complete the upgrade on the display computer before starting either application.

~~~text
Simulator only. Run bash install.sh on the display computer for the launch command.
~~~

### 6. Create the shortcut and start XHSI

**Display computer.** The warning and terminal fallback command appear before the question. You can start XHSI from the menu without typing the command.

~~~text
Warning: older shortcuts still start the previous XHSI.
Terminal fallback:
cd -- /home/pilot/XHSI\ Application && java -jar XHSI-XP12-Community.jar
Create a menu shortcut? [Y/n]
~~~

| Your reply | What happens |
|---|---|
| **Enter**, `y`, `Y`, `yes`, `Yes`, `YES` | Creates or updates the XHSI XP12 Community menu entry. |
| `n` or any other reply | Leaves the menu unchanged. Use the terminal fallback printed for your folder. |

On success, start X-Plane, load an aircraft, then follow the message below. The shortcut opens XHSI in your chosen folder so it can find your preferences.

~~~text
Open the application menu and type XHSI. Select XHSI XP12 Community.
~~~

If you decline, you see the first message. If terminal input ends before the script receives an answer, you see the second. Pressing Enter on a blank line still means yes.

~~~text
Shortcut unchanged.
No response. Shortcut unchanged.
~~~

## Restore the last scripted upgrade

Close both applications. On each upgraded computer, use the same account and open a terminal in the extracted package folder. Run the command once on each computer you want to restore.

~~~bash
bash install.sh --restore
~~~

If you run the installer more than once, **restore returns only to the state just before the most recent installation**. It uses the latest completed backup. Earlier backups remain in separate timestamped folders under `~/XHSI-Backups/` on each computer. To go back further, restore the files manually from the `original/` folder of the backup you want. Running the restore command again will not select an earlier backup.

The script checks that backup and shows the original destinations. It saves current items in a separate folder inside that backup. Items added by the upgrade are moved aside. If you accepted the shortcut, the script restores the previous entry or removes the new one from the menu. A declined shortcut is left alone.

The following example shows a display-only restore. The previous application used `XHSI.jar` and had no Community shortcut.

~~~text
XHSI R2 + WX-012A | --restore
Simulator: skipped
Display:   /home/pilot/XHSI Application
Use backup: /home/pilot/XHSI-Backups/20261218T210000.123456789Z
Keep current items inside this backup before restoring.
  Move aside: /home/pilot/XHSI Application/XHSI-XP12-Community.jar
  Restore: /home/pilot/XHSI Application/XHSI.jar
  Restore: /home/pilot/XHSI Application/XHSI.properties
  Move aside: /home/pilot/.local/share/applications/xhsi-xp12-community.desktop
Proceed with --restore? [y/N]
~~~

| Your reply | What happens |
|---|---|
| `y`, `Y`, `yes`, `Yes`, `YES` | Confirms the restore. Wait for the comparison to finish. |
| **Enter**, `n` or any other reply | Cancels. The backup remains available. |

If cancelled, the script reports the following.

~~~text
Cancelled. No files changed.
~~~

After confirmation, wait for all three lines. Keep the folder containing the files that were in place before the restore.

~~~text
Restoring: /home/pilot/XHSI-Backups/20261218T210000.123456789Z
Keeping current files in: /home/pilot/XHSI-Backups/20261218T210000.123456789Z/before-restore.C9Xq82Vb
PASS - Previous installation restored and compared with the backup.
~~~

**Each backup can be restored successfully only once.** If you run the command again, the script stops. It does not automatically try an older backup. The final line gives the location of the backup already restored.

~~~text
FAIL - Latest backup already restored.
FAIL - Incomplete. Keep X-Plane and XHSI closed.
Backup location: /home/pilot/XHSI-Backups/20261218T210000.123456789Z
~~~

## If the installer stops

**Before you confirm installation**, the installer makes no changes to your computer. Even if you answered `y` to the weather question, it waits for you to answer `y` (or another accepted yes) at the following prompt before creating a backup or changing files.

~~~text
Proceed with install? [y/N]
~~~

If the installer stops before that confirmation, correct the problem and safely rerun `bash install.sh`. Pressing Enter at this prompt cancels without making changes.

**If the installer stops after confirmation or during a restore**, keep both applications closed. Read the first error, save the terminal output and keep any backup or recovery paths shown. You may see only some of the lines below. The examples use angle brackets for values that vary. Do not type them. Linux utilities may also print their own diagnostics.

~~~text
FAIL - <reason>
FAIL - Incomplete. Keep X-Plane and XHSI closed.
Backup location: <backup folder>
Preserved files: <recovery folder>
~~~

### Command and package checks

Use one of the two commands above. Wait for any running installation or restore to finish. If a package file is missing, linked or damaged, extract a verified copy into a new folder. Do not launch either application after a failed copy.

~~~text
FAIL - Use bash install.sh [--restore]
FAIL - Close X-Plane and XHSI before continuing.
FAIL - Another upgrade or restore is active.
FAIL - Missing or linked file: <file>
FAIL - SHA-256 mismatch: <file>
FAIL - Invalid supplied mode.txt
~~~

### Folder selection

Check the actual installation paths. Choose at least one role. The application folder must contain an XHSI JAR or its preferences, and your account must be able to write to the selected locations.

~~~text
FAIL - Folder not found: <folder>
FAIL - Both roles skipped. No files changed.
FAIL - Invalid path: <path>
FAIL - Choose an installed folder outside the extracted ZIP.
FAIL - Keep backups outside both installations.
FAIL - Select the X-Plane root containing writable Resources/plugins.
FAIL - Keep the app and extracted ZIP outside plugins.
FAIL - Choose your writable installed application folder.
FAIL - Choose a folder with XHSI.properties or an XHSI JAR.
~~~

### Files, links and permissions

Check the named item and its permissions. If a link or an unexpected file type is involved, stop and check the original installation before changing anything.

~~~text
FAIL - Backup folder cannot be a link.
FAIL - Linked destination: <path>
FAIL - Expected folder: <path>
FAIL - Expected file: <path>
FAIL - Unsafe folder: <folder>
FAIL - Unsafe file: <file>
FAIL - Unsafe menu folder: <folder>
FAIL - Cannot read <path to mode.txt>
~~~

### Backup, copy or restore errors

Keep the original backup and any preserved files. If verification fails, save the output before trying another operation. A new installation creates a new backup and changes which backup the restore command selects.

~~~text
FAIL - No completed backup found.
FAIL - Backup integrity mismatch.
FAIL - Invalid backup paths.
FAIL - Backup mismatch: <source>
FAIL - Copy mismatch: <destination>
FAIL - mode.txt mismatch
FAIL - Restore mismatch: <destination>
FAIL - Unexpected item: <destination>
~~~

### Shortcut errors after PASS

The binary check runs before the menu update. If a failure follows PASS, keep both applications closed and check the named entry. The installer manages only this shortcut.

~~~text
FAIL - Menu entry changed during installation. Left it untouched.
FAIL - A menu entry appeared during installation. Left it untouched.
FAIL - Shortcut verification failed.
~~~

The file is `~/.local/share/applications/xhsi-xp12-community.desktop`. Its contents for the example folder are shown below. The script writes them automatically.

~~~text
[Desktop Entry]
Type=Application
Name=XHSI XP12 Community
Path=/home/pilot/XHSI Application
Exec=java -jar XHSI-XP12-Community.jar
Terminal=false
~~~

## Network settings for two computers

Preserve your existing working network configuration.

If remote instrument data is unavailable, verify that the simulator plugin has an enabled destination pointing to the display computer's local IPv4 address.

~~~
Plugins > XHSI > Settings
~~~

The standard receiving ports on the display computer are:

~~~
UDP 49020    Instruments
UDP 48003    Weather radar
~~~

Weather forwarding requires an enabled IPv4 unicast destination.

If necessary, allow incoming traffic from the simulator computer through the display computer's firewall. Do not disable the firewall or expose these ports to the Internet.

## Weather troubleshooting

### Red X over WX Radar

A red X indicates that XHSI is not receiving weather data.

One of the first things to check is a missing or unrecognized weather configuration file.

The supported values are:

~~~
Automatic
Manual
Disabled
~~~

Each value is case-sensitive. Only one value belongs in the file.

If your file contains an unrecognized value and you want automatic weather acquisition, **replace it with the supplied file**.

~~~
Weather-configuration/mode.txt
~~~

Restart X-Plane after changing this file.

If the problem continues, look for the following messages in the simulator log:

~~~
Log.txt
~~~

~~~
XHSI-weather: Unrecognized mode; acquisition disabled
XHSI-weather: Acquisition mode: Disabled
~~~

If you changed network destinations after startup or selected manual weather acquisition, use the following command when appropriate:

~~~
Plugins > XHSI Weather > Request / Resend RADR
~~~

### Weather reception available but no visible returns

- Confirm precipitation is present.
- Disable the terrain display.
- Enable weather radar.
- If necessary, select:

~~~
WX > On without standby
~~~

Weather return brightness and density may differ from the simulator display.

## XHSI title bar

The title bar still displays **Beta 3 RC3** after this upgrade.

## Old shortcuts

Old shortcuts may still open the original application. Use **XHSI XP12 Community** if you created the new menu shortcut. Run only one copy of XHSI at a time.

## Support

Reports are welcome in any language.

Include a short description of the problem, operating system, aircraft and installation arrangement. Screenshots and relevant redacted log excerpts are helpful.

Do not publish private information or complete configuration files.

[Report an XHSI problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml)

## Source and licensing

Corresponding source code, build instructions and applicable licenses are included.

The distributed binaries were built from the included source. An independent rebuild has not been performed.

For flight simulation only.

## Manual fallback

Use the following steps only if you choose to upgrade manually.

### 1. Back up before copying

Back up the complete application folder and the following simulator items before copying any files.

~~~
Resources/plugins/XHSI2_plugin/
Resources/plugins/xhsi-weather/     (if present)
Resources/plugins/XHSI_plugin.cfg   (if present)
~~~

Keep each computer's backup separate. Confirm that the backups contain your original files.

### 2. Simulator computer

This is the computer running X-Plane.

Open the following folder in the extracted ZIP.

~~~
Simulator-computer/
~~~

Copy its two plugin folders into the existing simulator plugins folder.

~~~
Resources/plugins/
~~~

The resulting locations must be:

~~~
Resources/plugins/XHSI2_plugin/64/lin.xpl
Resources/plugins/xhsi-weather/64/lin.xpl
~~~

Both files have the same name but perform different functions.

Merge existing folders and preserve all unrelated files. If your file manager does not clearly offer a merge option, copy the two individual plugin files into their respective folders instead.

Do not overwrite the complete simulator plugins directory.

### 3. Weather configuration

Check for the following file on the simulator computer.

~~~
Resources/plugins/xhsi-weather/mode.txt
~~~

- If `mode.txt` exists, weather is not working and you want automatic acquisition, **replace the existing file with the supplied one**.
- If `mode.txt` is missing and you want automatic acquisition, copy the supplied file into the weather plugin folder.
- Otherwise, leave the weather configuration unchanged.

Source file in the extracted ZIP

~~~
Weather-configuration/mode.txt
~~~

Destination in your X-Plane installation

~~~
Resources/plugins/xhsi-weather/mode.txt
~~~

The supplied file is already configured. No typing is necessary.

Do not enable automatic acquisition if another application requires exclusive access to X-Plane radar data.

### 4. Display computer

This is the computer running the XHSI application.

Copy the following file from the extracted ZIP into your existing XHSI application folder.

~~~
Display-computer/XHSI-XP12-Community.jar
~~~

Preserve your original application, saved preferences and other personal files.

If you are upgrading from the original XHSI, your existing application may be named:

~~~
XHSI.jar
~~~

Keep that file for recovery. Launch the new application using the instructions below.

**Verify installed files.** Run the first command inside the simulator's installed plugins folder and the second inside the installed XHSI application folder. Compare with the three expected hashes below before starting.

~~~bash
sha256sum XHSI2_plugin/64/lin.xpl xhsi-weather/64/lin.xpl
sha256sum XHSI-XP12-Community.jar
~~~

~~~
945341217472142424d8bae158891bb9644fd005f515f51cc5ae85d1133dac08  XHSI2_plugin/64/lin.xpl
f2932ad74d8187521cf6e6b034594009cb5e61c1fd6896efe4ca4f948d59fcde  xhsi-weather/64/lin.xpl
df5d8a670eb287ad23c804c6c6cc978d64a47c5e2dca1b1a2790b11b82775b5d  XHSI-XP12-Community.jar
~~~

### 5. Starting XHSI

Start X-Plane and load an aircraft.

Open a terminal inside the XHSI application folder containing your existing preferences.

~~~
XHSI.properties
~~~

Run:

~~~bash
java -jar XHSI-XP12-Community.jar
~~~

Starting from the correct folder allows XHSI to find your existing preferences.

### 6. Going back to your previous installation

Close X-Plane and XHSI on both computers.

Confirm that your backups are available before deleting anything.

**Simulator computer**

Delete only these two active plugin folders:

~~~
Resources/plugins/XHSI2_plugin/
Resources/plugins/xhsi-weather/
~~~

Copy the backed-up plugin folders into the existing plugins directory.

~~~
Resources/plugins/
~~~

If the weather folder was absent from your original backup, leave it absent.

Restore your original network configuration file from the backup.

~~~
Resources/plugins/XHSI_plugin.cfg
~~~

If no configuration file existed before the upgrade, remove the newly generated configuration file.

**Display computer**

Delete the newly installed application.

~~~
XHSI-XP12-Community.jar
~~~

Restore your original preferences from the backup.

~~~
XHSI.properties
~~~

If your previous installation already used the Community Edition JAR, restore that JAR from your backup as well.

Resume using your previous application and launch method.

For a two-computer installation, complete recovery on both computers before restarting.

### 7. Limits of a manual upgrade

- Interrupted file copies can leave an incomplete installation.
- Firewall changes must be reversed manually.
- Recovery depends on complete, accessible backups.
- Compatibility with every previous installation and personal modification cannot be guaranteed.
