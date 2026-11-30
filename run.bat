@echo off
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
javac --release 21 -d build\classes src\cat\*.java
if errorlevel 1 exit /b 1
java -cp build\classes cat.Game
