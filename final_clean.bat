@echo off
echo ========================================
echo FINAL COMPREHENSIVE CLEANUP
echo ========================================

echo Step 1: Stopping all processes...
gradlew --stop
taskkill /f /im java.exe 2>nul
taskkill /f /im javaw.exe 2>nul
taskkill /f /im studio64.exe 2>nul
timeout /t 3 /nobreak > nul

echo Step 2: Force deleting all build directories...
if exist "app\build" (
    echo Deleting app\build...
    rd /s /q "app\build" 2>nul
)
if exist ".gradle" (
    echo Deleting .gradle...
    rd /s /q ".gradle" 2>nul
)
if exist "build" (
    echo Deleting build...
    rd /s /q "build" 2>nul
)

echo Step 3: Waiting for file system...
timeout /t 5 /nobreak > nul

echo Step 4: Verifying cleanup...
if exist "app\build" (
    echo WARNING: app\build still exists
) else (
    echo SUCCESS: app\build deleted
)

echo ========================================
echo CLEANUP COMPLETED - RESTART ANDROID STUDIO
echo ========================================
echo.
echo NEXT STEPS:
echo 1. Close Android Studio completely
echo 2. Restart your computer (recommended)
echo 3. Open Android Studio
echo 4. Build the project
echo.
pause
