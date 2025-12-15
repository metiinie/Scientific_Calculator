@echo off
REM Run script for Scientific Calculator
REM Compiles and runs the application

echo Building and running Scientific Calculator...
echo.

REM Clean any class files from src first
for /r src %%f in (*.class) do del /q "%%f" 2>nul

REM Compile to build folder only
if not exist "build" mkdir build
javac -d build src\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Running application...
    echo.
    java -cp build CalculatorApp
) else (
    echo Cannot run application due to compilation errors.
)

pause

