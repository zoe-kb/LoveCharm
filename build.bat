@echo off
rem Compila backend y frontend (UTF-8), copia resources\ a out\ y ejecuta el juego. Requiere JDK 17+.
setlocal
cd /d "%~dp0"

set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac"
    set "JAVA=%JAVA_HOME%\bin\java"
)

if exist out rmdir /s /q out
mkdir out\backend out\frontend

"%JAVAC%" -encoding UTF-8 -Xlint:all -d out\backend backend\src\com\lovecharm\backend\*.java
if errorlevel 1 goto :fail
"%JAVAC%" -encoding UTF-8 -Xlint:all -cp out\backend -d out\frontend frontend\src\com\lovecharm\frontend\*.java
if errorlevel 1 goto :fail

xcopy resources out\resources /E /I /Y /Q >nul
if errorlevel 1 goto :fail

"%JAVA%" -cp "out\backend;out\frontend;out\resources" com.lovecharm.frontend.LoveCharmApp
exit /b %errorlevel%

:fail
echo.
echo ERROR: la compilacion fallo. Verifica que tienes un JDK 17+ (javac) instalado.
exit /b 1
