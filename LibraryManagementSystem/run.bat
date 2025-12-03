@echo off
echo Running Library Management System...
echo ===================================

REM Check if compiled classes exist
if not exist bin\main\LibraryApp.class (
    echo Classes not found. Compiling first...
    call compile.bat
)

REM Run the application
echo.
echo Starting Library Management System...
echo.
java -cp bin main.LibraryApp

pause