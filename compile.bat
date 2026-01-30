@echo off
set LIB_DIR=lib
set SRC_DIR=src\main\java
set BIN_DIR=target\classes

echo Cleaning old classes...
if exist %BIN_DIR% rmdir /s /q %BIN_DIR%
mkdir %BIN_DIR%

echo Compiling...
dir /s /b %SRC_DIR%\*.java > sources.txt
javac -d %BIN_DIR% -cp "%LIB_DIR%\*" @sources.txt
del sources.txt

echo Copying resources...
xcopy /s /e /y src\main\resources\* %BIN_DIR%\

if %ERRORLEVEL% equ 0 (
    echo Compilation successful!
) else (
    echo Compilation failed.
)
pause
