@echo off
REM ============================================================
REM E-Commerce Product Catalog - Run Script
REM ============================================================
REM This batch file runs the E-commerce application
REM Run this file to start: run.bat
REM ============================================================

echo.
echo ╔════════════════════════════════════════════════════════╗
echo ║  E-Commerce Product Catalog - RUN SCRIPT              ║
echo ║  Starting Application...                               ║
echo ╚════════════════════════════════════════════════════════╝
echo.

REM Check if bin directory exists
if not exist bin (
    echo ✗ Error: bin\ directory not found!
    echo Please run "compile.bat" first to compile the code.
    echo.
    pause
    exit /b 1
)

REM Check if Main.class exists
if not exist "bin\com\ecommerce\main\Main.class" (
    echo ✗ Error: Main.class not found in bin\ directory!
    echo Please run "compile.bat" first to compile the code.
    echo.
    pause
    exit /b 1
)

echo Starting E-Commerce Product Catalog Application...
echo.

REM Run the application with MySQL JDBC in classpath
java -cp "bin;lib\mysql-connector-j-9.6.0.jar" com.ecommerce.main.Main

echo.
echo ✓ Application closed
echo.
pause
