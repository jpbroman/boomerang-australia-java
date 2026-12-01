@echo off
rem Compiles the game into out\main. Requires a JDK (21 or later).
cd /d "%~dp0"
if exist out\main rmdir /s /q out\main
mkdir out\main
dir /s /b src\main\java\*.java > out\sources.txt
javac -encoding UTF-8 -d out\main @out\sources.txt
if errorlevel 1 exit /b 1
echo Build OK. Start from the out\main folder, e.g.:
echo   cd out\main ^&^& java BoomerangAustralia 2 0
