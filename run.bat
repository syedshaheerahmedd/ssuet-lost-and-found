@echo off
rem Compiles and starts the app. Needs JDK 17 or newer.
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK 17 or newer was not found. Install it from https://adoptium.net and try again.
    pause
    exit /b 1
)
javac -encoding UTF-8 -d out src\lostfound\*.java src\lostfound\ui\*.java
if errorlevel 1 (
    pause
    exit /b 1
)
copy /y src\lostfound\ui\logo.png out\lostfound\ui\ >nul
copy /y src\lostfound\ui\*.ttf out\lostfound\ui\ >nul
start "" javaw -cp out lostfound.Main
