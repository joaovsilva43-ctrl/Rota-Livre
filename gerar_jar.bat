@echo off
setlocal
cd /d "%~dp0"
if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build\classes || exit /b 1
mkdir dist || exit /b 1

javac -encoding UTF-8 --release 17 -d build\classes src\rotalivre\*.java
if errorlevel 1 (echo Falha na compilacao. & exit /b 1)

xcopy web build\classes\web /e /i /y >nul
if errorlevel 1 (echo Falha ao copiar web. & exit /b 1)

jar --create --file dist\rotalivre.jar --main-class rotalivre.App -C build\classes .
if errorlevel 1 (echo Falha ao gerar o JAR. & exit /b 1)

echo JAR gerado em dist\rotalivre.jar