# Linux x64 Rev09 | XHSI for X-Plane 12

Tested on Ubuntu 24.04 LTS with Java 21. Other x86-64 distributions may work. Install X-Plane 12 on the simulator computer and a graphical Java runtime on the display computer. On Ubuntu, use `openjdk-21-jre`. The headless package alone cannot display instruments.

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
- **Two computers** — choose **2** on the simulator machine first. Wait for **PASS**. Compare both plugin hashes there with the README. Then run the same full installer on the display machine, choose **3** and type `REMOTE` when prompted.

Enter paths without quotes. GLOBE is optional. Without its terrain tiles the terrain display is unavailable. Check the proposed changes, type `y` and wait for **PASS**. Continue to step 4.

## 3B. Upgrade

On one computer choose both existing folders. On two computers upgrade the simulator first, skipping the display folder. After **PASS**, verify the plugins there. On the display computer skip the X-Plane folder and confirm `REMOTE` if prompted. Finish both sides before starting either application. Keep the backups.

## 4. Start and check

Load an aircraft in X-Plane. On a trusted home network with two computers, open **Plugins → XHSI → Settings** and add the display computer’s IPv4 address as a destination on UDP 49020. Save. Weather uses UDP 48003. Choose **Plugins → XHSI Weather → Request / Resend RADR**. Keep these ports private.

Use **XHSI XP12 Community** in the applications menu if installed, or the launcher identified in the README. Check that the heading selection follows the cockpit. The title may still show Beta 3 RC3. Use the file hashes in the README to identify your build.

## Removal and recovery

Close both programs. From the matching extracted folder use `bash install.sh --remove` for a full installation or `bash install.sh --restore` for the last scripted upgrade. Restore only returns to the most recent backup. On two computers follow the matching README on each machine.

[Report a problem](https://github.com/Boricua66/XHSI-XP12/issues/new?template=community-problem.yml) with the ZIP filename, OS, X-Plane version, aircraft and what you saw. For two computers, include which one runs each part. Remove personal details from logs and screenshots.

[Beta 4 limits](https://github.com/Boricua66/XHSI-XP12/releases/tag/v1.0-beta4-windows-r4-linux-rev09) · [Previous releases](https://github.com/Boricua66/XHSI-XP12/releases)
