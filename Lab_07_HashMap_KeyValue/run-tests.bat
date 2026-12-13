@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

echo Compiling src and test...
javac -Xlint:all -d out src\*.java test\*.java
if errorlevel 1 (
    echo COMPILE FAILED
    exit /b 1
)

echo Running acceptance tests with assertions enabled...
java -ea -cp out LabTestRunner
exit /b %errorlevel%
