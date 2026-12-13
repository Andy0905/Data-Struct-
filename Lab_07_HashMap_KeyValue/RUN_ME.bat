@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

rem --- Locate Java -------------------------------------------------------
set "JAVAC_BIN="
set "JAVA_BIN="

for %%C in (javac.exe) do if not "%%~$PATH:C" == "" set "JAVAC_BIN=%%~$PATH:C"
for %%J in (java.exe)  do if not "%%~$PATH:J" == "" set "JAVA_BIN=%%~$PATH:J"

if not defined JAVAC_BIN if exist "C:\Users\New User\jdk21\bin\javac.exe" set "JAVAC_BIN=C:\Users\New User\jdk21\bin\javac.exe"
if not defined JAVA_BIN  if exist "C:\Users\New User\jdk21\bin\java.exe"  set "JAVA_BIN=C:\Users\New User\jdk21\bin\java.exe"

if not defined JAVAC_BIN (
    echo ERROR: javac.exe was not found. Install JDK 17+ or add it to PATH.
    pause
    exit /b 1
)
if not defined JAVA_BIN (
    echo ERROR: java.exe was not found. Install JDK 17+ or add it to PATH.
    pause
    exit /b 1
)

echo Using compiler: !JAVAC_BIN!
echo Using runtime:  !JAVA_BIN!
echo.

rem --- Compile -----------------------------------------------------------
if exist out rmdir /s /q out
mkdir out

"!JAVAC_BIN!" -d out src\*.java test\*.java
if errorlevel 1 (
    echo.
    echo COMPILE FAILED - see the messages above.
    pause
    exit /b 1
)

rem --- Run ---------------------------------------------------------------
echo Running acceptance tests...
"!JAVA_BIN!" -ea -cp out LabTestRunner
set "TEST_RC=%errorlevel%"

echo.
echo Running demonstration...
"!JAVA_BIN!" -cp out Lab07Demo

echo.
echo Running benchmark...
"!JAVA_BIN!" -cp out Benchmark

echo.
if "%TEST_RC%" == "0" (
    echo DONE: all acceptance tests passed.
) else (
    echo DONE: tests FAILED (exit code %TEST_RC%^).
)
pause
exit /b %TEST_RC%
