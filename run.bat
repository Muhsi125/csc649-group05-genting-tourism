@echo off
setlocal
cd /d "%~dp0"

if not exist "target\classes" mkdir "target\classes"

echo Compiling Java 8 sources...
javac -encoding UTF-8 -source 1.8 -target 1.8 -d target\classes src\main\java\com\genting\*.java
if errorlevel 1 (
    echo Compilation failed. Please check your JDK 1.8 installation.
    pause
    exit /b 1
)

echo Copying static resources...
xcopy /E /I /Y /Q "src\main\resources\*" "target\classes\" >nul

echo Starting Genting Tourism server...
java -cp target\classes com.genting.Main
endlocal
