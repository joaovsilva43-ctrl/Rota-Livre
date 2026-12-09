@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul || (echo JDK 17 ou superior necessario. & pause & exit /b 1)
if not exist build\classes mkdir build\classes
javac -encoding UTF-8 --release 17 -d build\classes src\rotalivre\*.java || (pause & exit /b 1)
if not exist build\classes\web mkdir build\classes\web
copy /Y web\* build\classes\web\ >nul || (pause & exit /b 1)
echo Acesse http://127.0.0.1:8799 (ou a porta PORT configurada).
java -cp build\classes rotalivre.App
pause
