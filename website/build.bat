@echo off
rem Turns the Java code into public\lostfound.js for the website. Needs JDK 17 or newer.
rem The first time, it downloads TeaVM (about 25 MB), the tool that does this.
cd /d "%~dp0"
if not exist lib (
    mkdir lib
    curl --fail --silent --show-error --remote-name-all --output-dir lib -K teavm.txt
    if errorlevel 1 (
        rmdir /s /q lib
        exit /b 1
    )
)
javac --release 17 -encoding UTF-8 -cp "lib\*" -d out ..\src\lostfound\*.java ..\src\lostfound\ui\*.java java\lostfound\*.java java\org\teavm\classlib\java\security\*.java Build.java
if errorlevel 1 exit /b 1
java -cp "out;lib\*" Build
