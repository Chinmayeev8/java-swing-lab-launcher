@echo off
cd /d "%~dp0"
if not exist bin mkdir bin

javac -encoding UTF-8 -d bin src\common\*.java src\gui\*.java src\lab1\*.java src\lab2\*.java src\lab3\*.java src\lab4\pkg1\*.java src\lab4\pkg2\*.java src\lab5\*.java src\lab6\*.java src\lab7\*.java src\lab8\*.java src\lab9\*.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

java -cp bin gui.LabApp

