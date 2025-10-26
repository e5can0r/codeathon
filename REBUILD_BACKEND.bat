@echo off
echo ========================================
echo Rebuilding Contest Platform Backend
echo ========================================

cd /d C:\Users\h\Desktop\codeathon\contest-platform

echo.
echo [1/2] Cleaning old build...
call mvnw.cmd clean

echo.
echo [2/2] Compiling with new SimpleJudgeService...
call mvnw.cmd compile

echo.
echo ========================================
echo Build Complete!
echo ========================================
echo.
echo Now restart your backend:
echo   cd contest-platform
echo   .\mvnw.cmd spring-boot:run
echo.
echo Or run from your IDE (IntelliJ/Eclipse)
echo ========================================

pause
