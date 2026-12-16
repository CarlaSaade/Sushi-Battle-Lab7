@echo off
cd /d "%~dp0"
set "MAVEN=%USERPROFILE%\tools\apache-maven-3.10.1\bin\mvn.cmd"
if not exist "%MAVEN%" set "MAVEN=mvn"
call "%MAVEN%" -f client\pom.xml javafx:run
pause
