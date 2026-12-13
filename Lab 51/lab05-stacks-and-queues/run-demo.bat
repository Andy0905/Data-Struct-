@echo off
rem Compiles and runs the demo, saving the console log to out\console-log.txt.
rem Usage (from the lab05-stacks-and-queues folder):  run-demo.bat
setlocal
if not exist out mkdir out
javac -Xlint:all -d out src\*.java test\*.java
if errorlevel 1 exit /b 1
java -cp out Lab05Demo > out\console-log.txt
type out\console-log.txt
echo.
echo Console log saved to out\console-log.txt
exit /b 0
