# XHSI XP12 Community Edition
## License and attribution notices

XHSI XP12 Community Edition is an independently maintained
modernization of the original XHSI flight simulation project.

It is intended for free distribution to the flight simulation
community under the applicable open-source licenses.

## Original project

XHSI - eXternal High-resolution Simulator Instruments

https://sourceforge.net/projects/xhsi/

Upstream source revision: r457.

Original contributors include Georg Gruetter, Marc Rogiers,
Nicolas Carel, and other contributors acknowledged in the
inherited source files.

The original contributors retain their respective rights.
This project does not claim ownership of their work.

## X-Plane 12 modernization

Project maintenance and development: Boricua66.

The modernization includes X-Plane 12 navigation database
compatibility, native dataref updates, packet handling,
direct weather radar acquisition, terrain integration,
replacement graphical resources, and CDU improvements.

The development history includes the accepted personal
XP12 v1.0 release and subsequent community development.

New project code, scripts, tests and artwork generators
are provided under GPL-2.0-or-later.

## Software license

The upstream XHSI project identifies its license as GNU
General Public License version 2.

Many inherited files expressly permit redistribution under
GPL version 2 or, at the recipient's option, a later version.

The GNU GPL version 2 text is included in GPL-2.0.txt.

Existing file-specific copyright statements, license grants
and disclaimers remain intact.

Some inherited headers refer to the GNU Lesser General
Public License in the paragraph describing the supplied
license copy, despite expressly granting GNU General Public
License redistribution rights elsewhere in the same header.

This inherited inconsistency has been retained rather than
silently changing the original licensing statements.

It is not intended to impose a different license on those
files or restrict any rights granted by their authors.

## Fonts

B612 Regular
B612 Bold
B612 Mono Regular

Copyright 2012 The B612 Project Authors.

Original project:
https://github.com/polarsys/b612

Distribution source:
https://github.com/google/fonts

Pinned distribution revision:
4662aa00aa3cbe69de11428b65ead922c2ab9683

The font files are distributed unmodified under the
SIL Open Font License version 1.1.

Their original license texts are included in this directory
and in the Java application resources.

The fonts remain under the OFL and are not relicensed
under the GNU GPL.

The original restricted AircraftCDU and AircraftInstruments
font files are excluded from the community candidate.

## Artwork

Community graphics were independently generated using:

Source/tools/graphics/CommunityGraphics.java
Source/tools/graphics/CommunityCduPanels.java

The artwork generators and original generated artwork
are provided under GPL-2.0-or-later.

Functional CDU button geometry derives from the inherited
GPL-covered ClickRegion definitions.

The original inherited image pixels are not used by the
replacement artwork generators.

B612 fonts are used for the generated text labels.

## Linux distribution

Boricua66, December 2026. Linux weather relay port (Dec 9), R2 range
telemetry (Dec 10), and WX-012A weather rendering (Dec 12).
On Dec 17, 2026 two attribution comments were added to the distributed
copies of packets.c and WeatherRadar.java. No executable source changed.
See Source/BUILD.md for the corresponding sources and build procedures.

## X-Plane SDK

The XPLM and Widgets interface headers in Source/SDK/CHeaders retain
their original notices. See X-Plane-SDK-License.txt in this directory.
No X-Plane executable, SDK runtime, Java runtime, commercial aircraft,
navigation database or terrain dataset is bundled.

## Disclaimer

No endorsement by the original XHSI maintainers, Laminar Research or
aircraft manufacturers is claimed. For flight simulation only.
Not for real-world navigation. All applicable warranty disclaimers remain in effect.
