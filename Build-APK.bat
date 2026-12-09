@echo off
cd /d "%~dp0"
call gradlew.bat assembleDebug
if errorlevel 1 (
  echo.
  echo Build gagal. Pastikan Android Studio sudah memasang Android SDK Platform 35.
  pause
  exit /b 1
)
echo.
echo APK tersedia di: app\build\outputs\apk\debug\app-debug.apk
pause
