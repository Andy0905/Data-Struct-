@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out
(for %%f in (src\*.java test\*.java) do @echo %%f) > sources.txt
javac -d out @sources.txt
if errorlevel 1 goto :fail

java -cp out NetworkRouteFinder
set "exitCode=%errorlevel%"
del sources.txt >nul 2>&1
exit /b %exitCode%

:fail
del sources.txt >nul 2>&1
echo Build failed.
exit /b 1
