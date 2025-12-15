@echo off
REM Simple compile command - Always compiles to build folder
REM Usage: compile.bat

echo Compiling to build folder...

if not exist "build" mkdir build

REM Clean any class files from src first
for /r src %%f in (*.class) do del /q "%%f" 2>nul

REM Compile with -d flag to specify build folder
javac -d build src\*.java

if %ERRORLEVEL% EQU 0 (
    echo Done! Class files are in build folder.
    echo.
    echo To run: java -cp build Main
) else (
    echo Compilation failed!
)

