@echo off
echo Compiling Library Management System...
echo =====================================

REM Create bin directory if it doesn't exist
if not exist bin mkdir bin

REM Compile all Java files
javac -d bin src\main\*.java src\main\model\*.java src\main\service\*.java src\main\repository\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilation successful!
    echo To run the application, use: java -cp bin main.LibraryApp
    echo.
) else (
    echo.
    echo Compilation failed! Please check for errors.
    echo.
)

pause