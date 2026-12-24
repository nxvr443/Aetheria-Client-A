@echo off
set "ANDROID_HOME=C:\Android\Sdk"
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot"
set "PATH=C:\Android\Sdk\platform-tools;C:\Android\Sdk\cmdline-tools\latest\bin;%PATH%"
cd /d "%~dp0"
call gradlew.bat :app:assembleRelease --stacktrace
