# XHSI XP12 Community Edition - R2 + WX-012A

Community-maintained improvements to XHSI for X-Plane 12.

This release is intended for existing Linux x64 installations.

## What's improved

- Navigation display range synchronization.
- Half-range distance labels.
- In fine mode, XHSI samples weather at each cell's center and draws
  neighboring cells with shared projected edges.

## Installation

1. Close X-Plane and XHSI.
2. Extract the downloaded ZIP.
3. Back up your existing application, both plugins and
   XHSI.properties outside their installation directories.
   Keep the two lin.xpl files in separate backup folders.
4. Replace the following files.

| Package file | Installation destination |
| --- | --- |
| Application/XHSI-XP12-Community.jar | Existing XHSI application directory |
| Telemetry/lin.xpl | X-Plane 12/Resources/plugins/XHSI2_plugin/64/ |
| Weather/lin.xpl | X-Plane 12/Resources/plugins/xhsi-weather/64/ |

5. Preserve your existing XHSI.properties file.
6. Start X-Plane and XHSI.

## Weather radar

Enable weather radar on the navigation display.

If precipitation returns are not visible, select
WX > On without standby.

Weather clearing and reappearance have been observed
during live simulator operation.

## Known limitations

- Automatic weather activation may require manual intervention.
- Weather return brightness and density may differ from
  the simulator's navigation display.
- The application title retains the Beta 3 RC3 identification.

## Reverting to your previous installation

Close X-Plane and XHSI. Restore your original application,
both plugins and preferences from your backup.

Restart both applications.

## Source and licensing

These binaries were built from the included source. An independent rebuild has not been performed.

Source code and build instructions are included in Source/.
License texts and contributor attribution are in Licenses/.

Based on the original XHSI project, revision 457.

For flight simulation only.
