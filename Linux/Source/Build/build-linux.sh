#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-2.0-or-later
# Boricua66, 2026-12-17. Portable paths for the recorded Linux build commands.
set -euo pipefail
SOURCE="$(cd "$(dirname "$0")/.." && pwd)"
SDK="$SOURCE/SDK"
mkdir "$SOURCE/out"
BUILD="$SOURCE/out/Telemetry"
mkdir -p "$BUILD/Objects" "$SOURCE/out/Weather"
mapfile -d '' FILES < <(find "$SOURCE/XHSI_plugin" -type f -name '*.c' -print0 | sort -z)
test "${#FILES[@]}" -eq 30 || { echo "BLOCKED: expected 30 C sources, found ${#FILES[@]}"; exit 1; }
declare -a objects=()
for src in "${FILES[@]}"; do
    name="$(basename "$src" .c)"
    obj="$BUILD/Objects/$name.o"
    test ! -e "$obj" || { echo "BLOCKED: duplicate object name $name"; exit 1; }
    extra=()
    if [[ "$name" == endianess ]]; then extra=(-include endian.h); fi
    echo "Compile: $name.c"
    gcc -std=gnu11 -fPIC -fvisibility=hidden -Wall -Wextra \
        -Werror=implicit-function-declaration -Werror=incompatible-pointer-types \
        -Werror=cast-function-type -Werror=int-conversion -Werror=type-limits \
        -DIBM=0 -DAPL=0 -DLIN=1 -DXPLM200=1 -DXPLM210=1 -DXPLM300=1 -DXPLM301=1 \
        -I"$SDK/CHeaders/XPLM" -I"$SDK/CHeaders/Widgets" \
        -I"$SOURCE/XHSI_plugin" "${extra[@]}" -c "$src" -o "$obj"
    objects+=("$obj")
done
gcc -shared -o "$BUILD/lin.xpl" "${objects[@]}" -lm

gcc -std=gnu11 -fPIC -fvisibility=hidden -Wall -Wextra -Werror \
    -DIBM=0 -DAPL=0 -DLIN=1 -DXPLM200=1 -DXPLM210=1 -DXPLM300=1 -DXPLM301=1 \
    -I"$SDK/CHeaders/XPLM" -shared "$SOURCE/WeatherPlugin/xhsi_weather.c" \
    -o "$SOURCE/out/Weather/lin.xpl"
