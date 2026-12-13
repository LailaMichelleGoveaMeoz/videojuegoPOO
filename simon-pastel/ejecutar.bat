@echo off
chcp 65001 >nul
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo.
    echo No se encontro Java. Instala un JDK 17 o superior y vuelve a intentarlo.
    echo.
    pause
    exit /b 1
)

if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    echo.
    echo No se pudo compilar el juego. Revisa que tengas un JDK 17 o superior.
    echo.
    pause
    exit /b 1
)

java -cp out com.simonpastel.Main
if errorlevel 1 pause
