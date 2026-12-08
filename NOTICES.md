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

The GNU GPL version 2 text is included in LICENSE.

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

Their original license texts are included under LICENSES
and in the Java application resources.

The fonts remain under the OFL and are not relicensed
under the GNU GPL.

The original restricted AircraftCDU and AircraftInstruments
font files are excluded from the community candidate.

## Artwork

Community graphics were independently generated using:

tools/graphics/CommunityGraphics.java
tools/graphics/CommunityCduPanels.java

The artwork generators and original generated artwork
are provided under GPL-2.0-or-later.

Functional CDU button geometry derives from the inherited
GPL-covered ClickRegion definitions.

The original inherited image pixels are not used by the
replacement artwork generators.

B612 fonts are used for the generated text labels.

## X-Plane SDK

The X-Plane SDK remains an external build-time dependency.

SDK attribution is retained in:

LICENSES/X-Plane-SDK-License.txt

## External dependencies

Java, Microsoft runtime libraries, X-Plane, commercial
aircraft, commercial navigation data and NOAA GLOBE
elevation data are not intended to be bundled with the
community distribution.

Users obtain the applicable external dependencies separately.

## Corresponding source

The final binary release must be accompanied by the
corresponding source code and applicable build procedures,
including the artwork generators and resource manifests.

## Release status

Community Candidate 6 passed the documented engineering
acceptance process on December 5, 2026.

The accepted native plugin is the Candidate 5 binary.

The stock X-Plane CDU improvements have been live-tested.

Equivalent live compatibility with every third-party
aircraft and CDU implementation has not been established.

The Community Edition is publicly distributed under its applicable licenses.

Historical personal-release documents are retained for
engineering reference and must not be confused with the
current community edition licensing and release status.

## Disclaimer

No endorsement by the original XHSI maintainers,
Laminar Research, or aircraft manufacturers is claimed.

For flight simulation only.
Not for real-world navigation.

The applicable license disclaimers and warranty
limitations remain in effect.
## Graphical installer (Beta 2)

The new Windows setup front end, build script and application manifest were added on December 6, 2026, under GPL-2.0-or-later. The existing installer and launcher components, Java application, and native plugin are unchanged from Beta 1. The new preferred source files are tools/installer/Setup.cs, tools/installer/Setup.manifest and build-setup.ps1.

## Version identification correction (Beta 2.1)


December 6, 2026: corrected the Java application release string and graphical setup version labels; regenerated the Java application, setup executable and installer integrity pins. All original attribution, resource licenses and native plugin functionality are preserved.


## Beta 3 RC2 (2026-12-07)
Role-based graphical setup, revised application installer and launcher, and preservation-oriented rollback handling. RC2 corrects the Java 8 x64 JRE download link, adds interactive re-detection, and checks version and architecture before installation. The Java application release string is updated; simulator protocol, native binary and application resources are unchanged. Original licenses and contributor attribution remain applicable.


## Beta 3 RC3 (2026-12-08)
Independent XHSI weather relay, original implementation under GPL-2.0-or-later. Includes weather plugin source and build procedure, configurable host modes, and passive local/remote launchers. Original telemetry plugin, packet format, graphics and third-party resource licenses are unchanged.


## Setup UI1 (2026-12-08)
Graphical setup usability corrections under GPL-2.0-or-later; the accepted application, native plugins and installer scripts are unchanged. Original notices remain applicable.


## Public Beta 3 documentation (2026-12-08)

Public README, release notes and user guide (Markdown and HTML) accompany the accepted RC3 UI1 binaries. The documentation is provided under GPL-2.0-or-later. Prior source, licenses, authorship and file-specific notices are retained. No third-party runtime or navigation/terrain dataset is bundled.
