@echo off
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo Using Java:
"%JAVA_HOME%\bin\java.exe" -version
echo.
echo Building APK...
call "%~dp0gradlew.bat" assembleDebug --stacktrace
echo.
echo Build exit code: %ERRORLEVEL%
