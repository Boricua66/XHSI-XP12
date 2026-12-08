@rem XHSI XP12 Community Edition
@rem XP12 modernization project: Boricua66
@rem Added during XHSI XP12 development.
@rem Last recorded development change: 2026-11-30.
@rem Existing copyright and license notices are preserved.
@rem SPDX-License-Identifier: GPL-2.0-or-later

@echo off
setlocal DisableDelayedExpansion
cd /d "%~dp0"

if not exist "%~dp0java-path.txt" goto missing
if not exist "%~dp0XHSI.properties" goto missing
if not exist "%~dp0XHSI-XP12-Community.jar" goto missing

set "JAVA="
set /p "JAVA="<"%~dp0java-path.txt"

if not defined JAVA goto missing
if not exist "%JAVA%" goto missing

set "MODE=Local"
if exist "%~dp0connection-mode.txt" set /p "MODE="<"%~dp0connection-mode.txt"
set "DIRECT=false"
if /i "%~1"=="passive" set "DIRECT=false"
if /i "%~1"=="--check" goto check

"%JAVA%" -Dxhsi.weather.direct=%DIRECT% -jar "%~dp0XHSI-XP12-Community.jar"
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" pause
exit /b %RESULT%

:check
echo PASS: Launcher configuration available.
echo Connection mode: %MODE%
echo Direct weather: %DIRECT%
echo Java: "%JAVA%"
echo Application: "%~dp0XHSI-XP12-Community.jar"
exit /b 0

:missing
echo ERROR: Application or runtime configuration missing.
exit /b 1
