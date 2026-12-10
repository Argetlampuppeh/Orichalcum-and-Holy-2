@echo off
title Building Orichalcum Armor (MC 1.21.1 / NeoForge 21.1.268)
echo Checking Gradle and compiling orichalcumarmor...
gradle build --no-daemon
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Build failed. Make sure Java 21 and Gradle 8.10+ are installed, or push this folder to GitHub to build via GitHub Actions.
    pause
    exit /b 1
)
echo.
echo SUCCESS! Copy build\libs\orichalcumarmor-1.0.0.jar into your Minecraft mods folder.
pause
