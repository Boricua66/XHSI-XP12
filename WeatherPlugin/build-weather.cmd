@echo off
setlocal

call "%~1"
if errorlevel 1 exit /b 1

pushd "%~4"
if errorlevel 1 exit /b 1

cl /nologo /TC /W4 /O2 /MD /LD /DIBM=1 /DAPL=0 /DLIN=0 /DXPLM200 /DXPLM210 /DXPLM300 /D_CRT_SECURE_NO_WARNINGS /I"%~2\CHeaders\XPLM" /Foxhsi_weather.obj "%~3" /link /MACHINE:X64 /OUT:win.xpl "%~2\Libraries\Win\XPLM_64.lib" ws2_32.lib

if errorlevel 1 exit /b 1

dumpbin /exports win.xpl > Exports.txt
if errorlevel 1 exit /b 1

dumpbin /headers win.xpl > Headers.txt
if errorlevel 1 exit /b 1

popd
exit /b 0