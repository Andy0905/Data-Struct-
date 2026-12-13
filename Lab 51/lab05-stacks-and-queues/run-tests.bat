@echo off
rem Compiles every source file and runs the acceptance tests.
rem Usage (from the lab05-stacks-and-queues folder):  run-tests.bat
setlocal
if not exist out mkdir out
javac -Xlint:all -d out src\*.java test\*.java
if errorlevel 1 exit /b 1
java -ea -cp out LabTestRunner
exit /b %errorlevel%
