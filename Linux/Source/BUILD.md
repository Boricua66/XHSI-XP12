# Building R2 + WX-012A

Work in the extracted Source directory. Use a fresh working copy.
The shipped binaries predate the two comment additions listed in
Licenses/NOTICES.md at the ZIP root. No independent rebuild was performed.

## Application on Windows

Use PowerShell with Temurin JDK 21 (original 21.0.13.1) on PATH.
From Source, with local scripts allowed, run

~~~powershell
& .\build-java.ps1 -SourceRoot $PWD.Path -OutputJar (Join-Path $PWD.Path 'XHSI-XP12-Community.jar')
~~~

The original script targets Java 8 and uses XHSI_app/src and
java-resources.txt. The artwork is already present. Its generators
are under tools/graphics and are separate from the application build.

## Native plugins on Linux x86-64

Use Bash 4.4+, GCC with glibc development headers, GNU findutils and
coreutils. The XPLM and Widgets headers from the XPSDK430 dependency
are included under SDK/CHeaders. From Source run

~~~bash
bash Build/build-linux.sh
~~~

This path-adapted build uses the recorded GCC options. It compiles the
30 C files under XHSI_plugin (excluding the Windows-only C++ entry),
links libm and writes out/Telemetry/lin.xpl. WeatherPlugin/xhsi_weather.c
produces out/Weather/lin.xpl. The out directory must not already exist.
Neither build installs files. See the root README.md for installation.
