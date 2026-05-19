@echo off
set "JAVA_HOME=C:\PROGRA~1\Android\ANDROI~1\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo Using Java:
"%JAVA_HOME%\bin\java.exe" -version
echo.
echo Building...
call gradlew.bat assembleDebug --no-daemon
echo EXIT CODE: %ERRORLEVEL%
