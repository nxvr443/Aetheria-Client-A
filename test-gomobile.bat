@echo off
set "ANDROID_HOME=C:\Android\Sdk"
set "ANDROID_NDK_HOME=C:\Android\Sdk\ndk\29.0.14206865"
set "PATH=%USERPROFILE%\go\bin;%PATH%"
cd /d "%~dp0hysteria\golib"
if not exist "..\libs" mkdir "..\libs"
echo Running gomobile bind...
gomobile bind -target=android/arm64,android/arm,android/amd64 -androidapi 29 -tags with_gvisor -trimpath -ldflags="-s -w -checklinkname=0" -o ..\libs\golib.aar .
if %ERRORLEVEL% EQU 0 (
    echo [OK] gomobile bind succeeded!
    dir "..\libs\golib.aar"
) else (
    echo [ERR] gomobile bind failed!
)
