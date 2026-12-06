@echo off
cd /d "%~dp0"
java -jar LaundryOMS.jar
if errorlevel 1 pause
