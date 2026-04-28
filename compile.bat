@echo off
REM ============================================================
REM E-Commerce Product Catalog - Compile Script
REM ============================================================
REM This batch file compiles all Java source files
REM Run this file to compile: compile.bat
REM ============================================================

echo.
echo ╔════════════════════════════════════════════════════════╗
echo ║  E-Commerce Product Catalog - COMPILE SCRIPT           ║
echo ╚════════════════════════════════════════════════════════╝
echo.

REM Check if bin directory exists, create if not
if not exist bin (
    mkdir bin
    echo ✓ Created bin\ directory
)

echo.
echo Compiling Java files...
echo ────────────────────────────────────────────────────────

REM Compile Java files with MySQL JDBC in classpath
javac -d bin -cp "lib\mysql-connector-j-9.6.0.jar" ^
  src\com\ecommerce\model\*.java ^
  src\com\ecommerce\db\*.java ^
  src\com\ecommerce\dao\*.java ^
  src\com\ecommerce\main\*.java

REM Check if compilation was successful
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ╔════════════════════════════════════════════════════════╗
    echo ║  ✓ COMPILATION SUCCESSFUL!                            ║
    echo ╚════════════════════════════════════════════════════════╝
    echo.
    echo Next step: Run "run.bat" to start the application
    echo.
) else (
    echo.
    echo ╔════════════════════════════════════════════════════════╗
    echo ║  ✗ COMPILATION FAILED!                                ║
    echo ╚════════════════════════════════════════════════════════╝
    echo.
    echo Troubleshooting:
    echo - Verify MySQL Connector JAR is in lib\ folder
    echo - Check file path: lib\mysql-connector-j-9.6.0.jar
    echo - Ensure all source files are in src\ folder
    echo.
    pause
)
