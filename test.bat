@echo off
rem Builds the game and the tests, then runs all JUnit tests (prints OK or the failures).
cd /d "%~dp0"
call build.bat > nul
if errorlevel 1 exit /b 1
set CP=out\main;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar
if exist out\test rmdir /s /q out\test
mkdir out\test
dir /s /b src\test\java\*.java > out\testsources.txt
javac -encoding UTF-8 -cp "%CP%" -d out\test @out\testsources.txt
if errorlevel 1 exit /b 1
java -cp "out\test;%CP%" org.junit.runner.JUnitCore boomerang.AllTests
