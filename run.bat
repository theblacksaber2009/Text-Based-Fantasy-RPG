@echo off
rem Launches AI Dungeon. Uses the local JDK 21 and Maven copy, or PATH versions if present.
setlocal
if exist "C:\Program Files\Java\jdk-21.0.11" set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.11"
set "MAVEN=%LOCALAPPDATA%\opencode-maven\apache-maven-3.9.9\bin\mvn.cmd"
if not exist "%MAVEN%" set "MAVEN=mvn"
call "%MAVEN%" javafx:run
endlocal
